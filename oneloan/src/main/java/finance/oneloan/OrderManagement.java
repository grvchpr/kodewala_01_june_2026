package finance.oneloan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import finance.oneloan.connection.DBConnection;

public class OrderManagement {
	public static void updateOrder(int id, String status) throws SQLException{
		String query = "update order_history set status=? where id = ? ";
		try (Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(query);){
			ps.setString(1, status);  // 1st placeholder: status
            ps.setInt(2, id);		  // 2nd placeholder: id
			
			int noOfRecordUpdated = ps.executeUpdate();
			System.out.println(query);
			System.out.println(" Total Record update : " + noOfRecordUpdated);
		}
	}
}
