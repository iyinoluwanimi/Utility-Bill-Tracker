package com.friendlyNeighbours.data.models;

import com.friendlyNeighbours.exceptions.AppException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

public class Neighbour implements Serializable {
    private final User user;
    private String flatNumber;
    private int adults, children;
    private boolean active = true;
    private final Set<BillType> exempt = EnumSet.noneOf(BillType.class);

    public Neighbour(User user, String flatNumber, int adults, int children) {
        if (user == null) throw new AppException("A neighbour needs a user account");

        validate(flatNumber, adults, children);
        this.user = user; this.flatNumber = flatNumber; this.adults = adults; this.children = children;
    }
    public User getUser() { return user; }
    public String getFlatNumber() { return flatNumber; }
    public int getAdults() { return adults; }
    public int getChildren() { return children; }
    public boolean isActive() { return active; }
    public Set<BillType> getExempt() { return exempt; }

    public void update(String flatNumber, int adults, int children, boolean active) {
        validate(flatNumber, adults, children);
        this.flatNumber = flatNumber; this.adults = adults; this.children = children; this.active = active;
    }

    public BigDecimal weightedPeople() {
        return BigDecimal.valueOf(adults).add(BigDecimal.valueOf(children).multiply(new BigDecimal("0.5")));
    }

    public static void validate(String flat, int adults, int children) {
        if (flat == null || flat.isBlank()) throw new AppException("Flat number cannot be empty");
        if (adults < 1) throw new AppException("A flat needs at least 1 adult");
        if (children < 0) throw new AppException("Children cannot be negative");
    }
}

