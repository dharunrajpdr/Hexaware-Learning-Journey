
package com.orderservice.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public record OrderSummary(
        int orderId,
        String customerName,
        String productName,
        int quantity,
        BigDecimal totalAmount,
        String status,
        Timestamp createdAt
) {
}
