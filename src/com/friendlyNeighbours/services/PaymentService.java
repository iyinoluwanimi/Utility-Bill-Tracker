package com.friendlyNeighbours.services;
import com.friendlyNeighbours.data.models.*;
import com.friendlyNeighbours.data.repositories.AllocationRepository;
import com.friendlyNeighbours.exceptions.AppException;
import java.math.BigDecimal;


public class PaymentService {
    private final AllocationRepository allocationRepo;
    public PaymentService(AllocationRepository allocationRepo) { this.allocationRepo = allocationRepo; }
    public void submit(BillAllocation allocation, BigDecimal amount) {

        BigDecimal open = allocation.getBalance().subtract(allocation.getPending());

        if (amount == null || amount.signum() <= 0 || amount.compareTo(open) > 0) {
            throw new AppException("Enter an amount above 0 and not more than " + open);
        }

        allocation.getPayments().add(new Payment(amount));
        allocationRepo.save();
    }

    public void review(Payment payment, boolean approve) {
        if (payment.getStatus() != PaymentStatus.PENDING)
            throw new AppException("Already reviewed");

        if (approve)
            payment.confirm();
        else
            payment.reject();

        allocationRepo.save();
    }
}

