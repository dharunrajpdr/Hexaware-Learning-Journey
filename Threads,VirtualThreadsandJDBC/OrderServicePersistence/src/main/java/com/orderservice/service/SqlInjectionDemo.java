
package com.orderservice.service;

import com.orderservice.config.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class SqlInjectionDemo {

    public void demonstrate() throws SQLException {

        String maliciousInput = "' OR '1'='1";

        System.out.println("\n========== SQL INJECTION DEMO ==========");

        // =====================================
        // UNSAFE: STATEMENT WITH CONCATENATION
        // =====================================

        String unsafeSql =
                "SELECT order_id, customer_name FROM orders " +
                "WHERE customer_name = '" +
                maliciousInput + "'";

        System.out.println("\nUnsafe SQL:");
        System.out.println(unsafeSql);

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet =
                     statement.executeQuery(unsafeSql)) {

            int count = 0;

            while (resultSet.next()) {

                count++;

                System.out.println(
                        "Returned order: "
                                + resultSet.getInt("order_id")
                                + " | "
                                + resultSet.getString("customer_name")
                );
            }

            System.out.println(
                    "Unsafe query returned rows: " + count
            );
        }

        // =====================================
        // SAFE: PREPAREDSTATEMENT
        // =====================================

        String safeSql =
                "SELECT order_id, customer_name FROM orders " +
                "WHERE customer_name = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(safeSql)) {

            statement.setString(1, maliciousInput);

            try (ResultSet resultSet = statement.executeQuery()) {

                int count = 0;

                while (resultSet.next()) {

                    count++;

                    System.out.println(
                            "Returned order: "
                                    + resultSet.getInt("order_id")
                    );
                }

                System.out.println(
                        "\nPreparedStatement returned rows: " + count
                );
            }
        }

        System.out.println(
                "\nPreparedStatement treats the input as data, "
                + "not SQL code."
        );
    }
}
