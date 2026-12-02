
package com.orderservice.dao;

import com.orderservice.config.DBConnection;
import com.orderservice.model.Order;
import com.orderservice.model.OrderSummary;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDao {

    // =========================================
    // CREATE ORDER
    // =========================================

    public int create(Order order) throws SQLException {

        String sql =
                "INSERT INTO orders " +
                "(customer_id, customer_name, product_id, " +
                "quantity, total_amount, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, order.getCustomerId());
            statement.setString(2, order.getCustomerName());
            statement.setInt(3, order.getProductId());
            statement.setInt(4, order.getQuantity());
            statement.setBigDecimal(5, order.getTotalAmount());
            statement.setString(6, order.getStatus());

            statement.executeUpdate();

            try (ResultSet resultSet =
                         statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Order creation failed");
    }

    // =========================================
    // FIND ORDER BY ID
    // =========================================

    public Optional<Order> findById(int orderId)
            throws SQLException {

        String sql =
                "SELECT * FROM orders WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapOrder(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // UPDATE ORDER STATUS
    // =========================================

    public boolean updateStatus(int orderId, String status)
            throws SQLException {

        String sql =
                "UPDATE orders SET status = ? WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, orderId);

            return statement.executeUpdate() > 0;
        }
    }

    // =========================================
    // DELETE ORDER
    // =========================================

    public boolean delete(int orderId) throws SQLException {

        String sql =
                "DELETE FROM orders WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            return statement.executeUpdate() > 0;
        }
    }

    // =========================================
    // LIST ALL ORDERS
    // =========================================

    public List<Order> list() throws SQLException {

        List<Order> orders = new ArrayList<>();

        String sql =
                "SELECT * FROM orders ORDER BY order_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                orders.add(mapOrder(resultSet));
            }
        }

        return orders;
    }

    // =========================================
    // READ DATABASE VIEW
    // =========================================

    public List<OrderSummary> listOrderSummary()
            throws SQLException {

        List<OrderSummary> summaries = new ArrayList<>();

        String sql =
                "SELECT * FROM vw_order_summary ORDER BY order_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                OrderSummary summary = new OrderSummary(
                        resultSet.getInt("order_id"),
                        resultSet.getString("customer_name"),
                        resultSet.getString("product_name"),
                        resultSet.getInt("quantity"),
                        resultSet.getBigDecimal("total_amount"),
                        resultSet.getString("status"),
                        resultSet.getTimestamp("created_at")
                );

                summaries.add(summary);
            }
        }

        return summaries;
    }

    // =========================================
    // RESULTSET TO ORDER OBJECT
    // =========================================

    private Order mapOrder(ResultSet resultSet)
            throws SQLException {

        return new Order(
                resultSet.getInt("order_id"),
                resultSet.getInt("customer_id"),
                resultSet.getString("customer_name"),
                resultSet.getInt("product_id"),
                resultSet.getInt("quantity"),
                resultSet.getBigDecimal("total_amount"),
                resultSet.getString("status"),
                resultSet.getTimestamp("created_at")
        );
    }
}
