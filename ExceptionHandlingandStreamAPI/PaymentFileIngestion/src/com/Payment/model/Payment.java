
package com.payment.model;

public class Payment {

    private final String paymentId;
    private final String customer;
    private final String paymentMode;
    private final double amount;
    private final String status;

    public Payment(String paymentId, String customer,
                   String paymentMode, double amount,
                   String status) {

        this.paymentId = paymentId;
        this.customer = customer;
        this.paymentMode = paymentMode;
        this.amount = amount;
        this.status = status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getCustomer() {
        return customer;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return paymentId + " | "
                + customer + " | "
                + paymentMode + " | "
                + amount + " | "
                + status;
    }
}
