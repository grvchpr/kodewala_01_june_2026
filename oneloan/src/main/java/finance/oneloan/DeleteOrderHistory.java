package finance.oneloan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import finance.oneloan.connection.DBConnection;

public class DeleteOrderHistory {

    public static void deleteOrderHistory(int id) throws SQLException {

        String query = "DELETE FROM order_history WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, id);

            int rowsDeleted = ps.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("Order deleted successfully with id: "+id);
                System.out.println("Total records deleted: " + rowsDeleted);
            } else {
                System.out.println("No order found with ID 103.");
            }
        }
    }
}