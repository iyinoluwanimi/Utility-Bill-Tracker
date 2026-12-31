package com.friendlyNeighbours.data.models;

import com.friendlyNeighbours.exceptions.AppException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment implements Serializable {
    private final BigDecimal amount;
    private final LocalDateTime submittedAt = LocalDateTime.now();
    private PaymentStatus status = PaymentStatus.PENDING;

    public Payment(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new AppException("Payment must be above zero");
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void confirm() {
        status = PaymentStatus.CONFIRMED;
    }

    public void reject() {
        status = PaymentStatus.REJECTED;
    }

}