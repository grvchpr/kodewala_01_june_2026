
package com.ecommerce;

import java.sql.Connection;
import java.sql.SQLException;

import com.ecommerce.dao.DBConnection;

public class DBConnectionTest {

    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection()) {
            System.out.println("MySQL connection successful!");
            System.out.println(
                "Connected database: "
                + connection.getCatalog()
            );
        } catch (SQLException e) {
            System.err.println("MySQL connection failed:");
            e.printStackTrace();
        }
    }
}
