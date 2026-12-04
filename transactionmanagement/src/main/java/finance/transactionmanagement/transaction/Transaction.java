package finance.transactionmanagement.transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import finance.transactionmanagement.connection.DBConnection;

public class Transaction {
	public static void doTxn(String fromAccount, 
							String toAccount, 
							int txnAmount) {
		String balanceQuery = 
				"select balance from account where account_number=?";
		String updateQuery = 
				"update account set balance=? where account_number=?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			// disable auto commit
			con.setAutoCommit(false);
			
			int senderBalance;
			// Step 1: Debit Retrieve Sender's Balance
			try ( PreparedStatement ps = 
					con.prepareStatement(balanceQuery)){
				ps.setString(1, fromAccount);
				try (ResultSet rs = ps.executeQuery()){
					if(!rs.next()) {
						throw new SQLException
						( "Sender account not found: " + fromAccount);
					}
					senderBalance = rs.getInt(1);
				}
			}
			 System.out.println(
	                    "Available Balance in SBI Acct "
	                    + fromAccount + " : " + senderBalance);
			 
			 // Step 2: Validate the transaction amount.
			 if (txnAmount <= 0) {
				 throw new SQLException(
						 "Amonut must be positive."
						 );
			 }
			 if (senderBalance < txnAmount) {
				 throw new SQLException(
						 "Insufficient Balance"
						 );
			 }
			 
			 // Step 3: Debit from Sender
			 try (PreparedStatement ps = 
					 con.prepareStatement(updateQuery)){
				 senderBalance = senderBalance - txnAmount;
				 ps.setInt(1, senderBalance);
				 ps.setString(2, fromAccount);
				 
				 int rowsUpdated = ps.executeUpdate();

	                if (rowsUpdated != 1) {
	                    throw new SQLException(
	                            "Unable to debit sender account.");
	                }
			 }
			 int receiverBalance;
			 
			 // Step 4: Retrieve receiver's balance
			 try ( PreparedStatement ps = 
						con.prepareStatement(balanceQuery)){
					ps.setString(1, toAccount);
					try (ResultSet rs = ps.executeQuery()){
						if(!rs.next()) {
							throw new SQLException
							( "Sender account not found: " + toAccount);
						}
						receiverBalance = rs.getInt(1);
					}
				}
			 
			 System.out.println(
	                    "Available Balance in SBI Acct "
	                    + toAccount + " : " + receiverBalance);
			
			 // Step 5: Credit the receiver
			 try (PreparedStatement ps = 
					 con.prepareStatement(updateQuery)){
				 receiverBalance = receiverBalance + txnAmount;
				 
				 ps.setInt(1, receiverBalance);
				 ps.setString(2, toAccount);
				 
				 int rowsUpdated = ps.executeUpdate();

	                if (rowsUpdated != 1) {
	                    throw new SQLException(
	                            "Unable to credit receiver account.");
	                }
			 }
			 
			// Step 6: Commit both operations.
	            con.commit();

	            System.out.println("Transaction successful!");
	            System.out.println("Amount transferred: " + txnAmount);
	            
		} catch (SQLException e) {

            // Roll back the transaction if an operation fails.
            if (con != null) {
                try {
                    con.rollback();
                    System.out.println(
                            "Transaction rolled back.");
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
            }

            e.printStackTrace();

        } finally {

            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}