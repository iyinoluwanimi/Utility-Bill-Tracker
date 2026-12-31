package com.friendlyNeighbours.services;
import com.friendlyNeighbours.data.models.*;
import com.friendlyNeighbours.data.repositories.AllocationRepository;
import com.friendlyNeighbours.data.repositories.NeighbourRepository;
import com.friendlyNeighbours.dtos.responses.BalanceResponse;
import com.friendlyNeighbours.exceptions.AppException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BillingService {
    private final NeighbourRepository neighbourRepository;
    private final AllocationRepository allocationRepository;

    public BillingService(NeighbourRepository neighbourRepository, AllocationRepository allocationRepository) {
        this.neighbourRepository = neighbourRepository;
        this.allocationRepository = allocationRepository;
    }


    public void createBill(Bill bill, List<Neighbour> people, Map<Neighbour, BigDecimal> units) {
        for (BillAllocation existing : allocationRepository.findAll()) {
            Bill other = existing.getBill();
            if (other.getType() == bill.getType() && other.getMonth().equals(bill.getMonth())
                    && other.getLabel().equalsIgnoreCase(bill.getLabel())) {
                throw new AppException("That bill already exists for " + bill.getMonth());
            }
        }
        if (people.isEmpty()) {
            throw new AppException("Nobody is left to pay this bill");
        }

        List<BigDecimal> amounts = new ArrayList<>();
        if (bill.getMethod() == SplitMethod.BY_USAGE) {
            BigDecimal totalReadings = BigDecimal.ZERO;
            for (Neighbour person : people) {
                BigDecimal reading = units.get(person);
                if (reading == null || reading.signum() < 0) {
                    throw new AppException("Every flat needs a reading of 0 or more");
                }
                totalReadings = totalReadings.add(reading);
            }
            if (totalReadings.compareTo(bill.getFigure()) != 0) {
                throw new AppException("Readings add up to " + totalReadings + ", not " + bill.getFigure());
            }
            for (Neighbour person : people) {
                amounts.add(units.get(person).multiply(bill.getRate()).setScale(2, RoundingMode.HALF_UP));
            }
        } else if (bill.getMethod() == SplitMethod.PER_PERSON) {
            for (Neighbour person : people) {
                amounts.add(bill.getFigure().multiply(person.weightedPeople()).setScale(2, RoundingMode.HALF_UP));
            }
        } else {
            BigDecimal allShares = BigDecimal.ZERO;
            for (Neighbour person : people) {
                allShares = allShares.add(person.weightedPeople());
            }
            BigDecimal alreadyShared = BigDecimal.ZERO;
            for (int i = 0; i < people.size(); i++) {
                BigDecimal share;
                if (i == people.size() - 1) {
                    share = bill.getFigure().subtract(alreadyShared);
                } else {
                    share = bill.getFigure().multiply(people.get(i).weightedPeople())
                            .divide(allShares, 2, RoundingMode.HALF_UP);
                }
                alreadyShared = alreadyShared.add(share);
                amounts.add(share);
            }
        }

        for (int i = 0; i < people.size(); i++) {
            allocationRepository.add(new BillAllocation(people.get(i), bill, amounts.get(i)));
        }
    }

    public List<BillAllocation> allocationsFor(Neighbour neighbour) {
        return allocationRepository.findByNeighbour(neighbour);
    }

    public List<BillAllocation> allocations() { return allocationRepository.findAll(); }

    public List<BalanceResponse> balances() {
        List<BalanceResponse> responses = new ArrayList<>();
        for (Neighbour neighbour : neighbourRepository.findAll()) {
            BigDecimal outstanding = BigDecimal.ZERO;
            for (BillAllocation allocation : allocationsFor(neighbour)) {
                outstanding = outstanding.add(allocation.getBalance());
            }
            responses.add(new BalanceResponse(neighbour.getUser().getName(), outstanding));
        }
        return responses;
    }
}
