
package com.orderservice.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Order {

    private int orderId;
    private int customerId;
    private String customerName;
    private int productId;
    private int quantity;
    private BigDecimal totalAmount;
    private String status;
    private Timestamp createdAt;

    public Order(int orderId, int customerId,
                 String customerName, int productId,
                 int quantity, BigDecimal totalAmount,
                 String status, Timestamp createdAt) {

        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Order(int customerId, String customerName,
                 int productId, int quantity,
                 BigDecimal totalAmount, String status) {

        this(0, customerId, customerName, productId,
                quantity, totalAmount, status, null);
    }

    public int getOrderId() {
        return orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {

        return "Order{" +
                "orderId=" + orderId +
                ", customer='" + customerName + '\'' +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                '}';
    }
}
