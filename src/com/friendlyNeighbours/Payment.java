package com.friendlyNeighbours;

import java.time.LocalDateTime;

public class Payment {
    private float amount;
    private LocalDateTime submittedAt;
    private PaymentStatus status;

    public Payment(float amount, LocalDateTime submittedAt) {

        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        if (submittedAt == null) {
            throw new IllegalArgumentException("Payment date cannot be null");
        }

        this.amount = amount;
        this.submittedAt = submittedAt;
        this.status = PaymentStatus.PENDING;
    }

    public void confirm() {
        status = PaymentStatus.CONFIRMED;
    }

    public void reject() {
        status = PaymentStatus.REJECTED;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public float getAmount() {
        return amount;
    }
}