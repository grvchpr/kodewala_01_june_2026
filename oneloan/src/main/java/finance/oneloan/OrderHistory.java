package finance.oneloan;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import finance.oneloan.connection.DBConnection;

public class OrderHistory {

    public static void getOrderHistory()
            throws SQLException {

        String query = "SELECT * FROM order_history";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            System.out.printf(
                    "+------+---------------+--------+--------+%n");
            System.out.printf(
                    "| %-4s | %-13s | %-6s | %-6s |%n",
                    "id", "item", "price", "status");
            System.out.printf(
                    "+------+---------------+--------+--------+%n");

            while (resultSet.next()) {
                int id = resultSet.getInt(1);
                String item = resultSet.getString(2);
                int price = resultSet.getInt(3);
                String status = resultSet.getString(4);

                System.out.printf(
                        "| %-4d | %-13s | %-6d | %-6s |%n",
                        id, item, price, status);
            }

            System.out.printf(
                    "+------+---------------+--------+--------+%n");
        }
    }
}