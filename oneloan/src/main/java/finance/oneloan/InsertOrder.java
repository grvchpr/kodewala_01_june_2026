package finance.oneloan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import finance.oneloan.connection.DBConnection;

public class InsertOrder {
	public static void insertRecord() throws SQLException {
		String query = "insert into order_history(id, item, price, status) values(?, ?, ?, ?)";
		try (Connection con = DBConnection.getConnection(); 
				PreparedStatement ps = con.prepareStatement(query);) {
			ps.setInt(1, 103);
			ps.setString(2, "Macbook M1 Pro");
			ps.setInt(3, 130000);
			ps.setString(4, "HOLD");

			int noOfRecordUpdated = ps.executeUpdate();
			System.out.println(query);
			System.out.println(" Total Record update : " + noOfRecordUpdated);
		}
	}
}
