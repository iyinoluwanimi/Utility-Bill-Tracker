package com.friendlyNeighbours.data.models;

import com.friendlyNeighbours.exceptions.AppException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BillAllocation implements Serializable {
    private final Neighbour neighbour;
    private final Bill bill;
    private final BigDecimal amountDue;
    private final List<Payment> payments = new ArrayList<>();

    public BillAllocation(Neighbour neighbour, Bill bill, BigDecimal amountDue) {
        if (neighbour == null || bill == null) {
            throw new AppException("Allocation needs a neighbour and a bill");
        }
        if (amountDue == null || amountDue.signum() < 0) {
            throw new AppException("Amount due cannot be negative");
        }
        this.neighbour = neighbour;
        this.bill = bill;
        this.amountDue = amountDue;
    }

    public Neighbour getNeighbour() { return neighbour; }
    public Bill getBill() { return bill; }
    public List<Payment> getPayments() { return payments; }
    public BigDecimal getAmountDue() { return amountDue; }

    private BigDecimal totalOf(PaymentStatus status) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : payments) {
            if (payment.getStatus() == status) {
                total = total.add(payment.getAmount());
            }
        }
        return total;
    }

    public BigDecimal getAmountPaid() { return totalOf(PaymentStatus.CONFIRMED); }

    public BigDecimal getPending() { return totalOf(PaymentStatus.PENDING); }

    public BigDecimal getBalance() { return amountDue.subtract(getAmountPaid()); }

    public BillStatus getStatus() {
        if (getBalance().signum() == 0) {
            return BillStatus.PAID;
        }
        if (getAmountPaid().signum() == 0) {
            return BillStatus.UNPAID;
        }
        return BillStatus.PARTIALLY_PAID;
    }
}