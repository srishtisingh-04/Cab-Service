package com.cabbooking.dto;

import com.cabbooking.model.PaymentMethod;

public class PaymentDTO {
    private Long rideId;
    private Double amount;
    private PaymentMethod paymentMethod;
    private String transactionId;

    // Constructors
    public PaymentDTO() {}

    public PaymentDTO(Long rideId, Double amount, PaymentMethod paymentMethod) {
        this.rideId = rideId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public Long getRideId() { return rideId; }
    public void setRideId(Long rideId) { this.rideId = rideId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
}
