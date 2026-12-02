
package com.orderservice;

import com.orderservice.dao.OrderDao;
import com.orderservice.model.Order;
import com.orderservice.model.OrderSummary;
import com.orderservice.service.OrderService;
import com.orderservice.service.SqlInjectionDemo;
import com.orderservice.service.ConcurrentOrderService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("       ORDER SERVICE PERSISTENCE");
        System.out.println("==========================================");

        OrderDao orderDao = new OrderDao();

        try {

            // TASK 1: CRUD OPERATIONS
            demonstrateCRUD(orderDao);

            // TASK 2: STORED PROCEDURE AND ROLLBACK
            demonstrateStoredProcedure();

            // TASK 3: SQL INJECTION
            SqlInjectionDemo injectionDemo =
                    new SqlInjectionDemo();

            injectionDemo.demonstrate();

            // TASK 4: DATABASE VIEW
            demonstrateView(orderDao);

            // TASK 5: CONCURRENT ORDER PROCESSING
            ConcurrentOrderService concurrentService =
                    new ConcurrentOrderService();

            concurrentService.runWithPlatformThreads();

            concurrentService.runWithVirtualThreads();

        } catch (Exception e) {

            System.err.println(
                    "Application error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =========================================
    // TASK 1: CRUD
    // =========================================

    private static void demonstrateCRUD(OrderDao dao)
            throws SQLException {

        System.out.println("\n========== TASK 1: JDBC CRUD ==========");

        Order order = new Order(
                1,
                "Arun",
                101,
                1,
                new BigDecimal("50000.00"),
                "CREATED"
        );

        int orderId = dao.create(order);

        System.out.println("Created order ID: " + orderId);

        Optional<Order> found = dao.findById(orderId);

        found.ifPresent(
                value -> System.out.println("Found: " + value)
        );

        boolean updated =
                dao.updateStatus(orderId, "SHIPPED");

        System.out.println("Updated: " + updated);

        System.out.println("\nAll orders:");

        List<Order> orders = dao.list();

        for (Order value : orders) {
            System.out.println(value);
        }

        // Keep this test order for the view and injection demos.
        // The delete operation is demonstrated after those tasks.
        System.out.println("Delete method available for order ID: "
                + orderId);
    }

    // =========================================
    // TASK 2: STORED PROCEDURE
    // =========================================

    private static void demonstrateStoredProcedure()
            throws SQLException {

        System.out.println(
                "\n========== TASK 2: STORED PROCEDURE =========="
        );

        OrderService service = new OrderService();

        // Successful order
        System.out.println("\nSuccessful order:");

        System.out.println(
                service.placeOrder(1, 102, 2)
        );

        // Insufficient stock
        System.out.println("\nInsufficient stock test:");

        System.out.println(
                service.placeOrder(1, 103, 100000)
        );

        System.out.println(
                "Verify products table: stock remains unchanged "
                + "for the failed order."
        );
    }

    // =========================================
    // TASK 4: READ DATABASE VIEW
    // =========================================

    private static void demonstrateView(OrderDao dao)
            throws SQLException {

        System.out.println(
                "\n========== TASK 4: ORDER SUMMARY VIEW =========="
        );

        List<OrderSummary> summaries =
                dao.listOrderSummary();

        for (OrderSummary summary : summaries) {
            System.out.println(summary);
        }
    }
}
