
package com.orderservice.service;

import com.orderservice.config.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class OrderService {

    public void placeOrder(int customerId,
                           int productId,
                           int quantity) throws SQLException {

        String sql = "{CALL sp_place_order(?, ?, ?, ?, ?)}";

        try (Connection connection = DBConnection.getConnection();
             CallableStatement statement =
                     connection.prepareCall(sql)) {

            // IN parameters
            statement.setInt(1, customerId);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);

            // OUT parameters
            statement.registerOutParameter(4, Types.VARCHAR);
            statement.registerOutParameter(5, Types.INTEGER);

            statement.execute();

            String status = statement.getString(4);
            int orderId = statement.getInt(5);

            System.out.println("\nStored Procedure Result");
            System.out.println("Status: " + status);
            System.out.println("Order ID: " + orderId);

            if ("FAILED: Insufficient stock".equals(status)) {
                System.out.println(
                        "Rollback confirmed: no order was created."
                );
            }
        }
    }
}
