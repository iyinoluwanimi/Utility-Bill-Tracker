package com.friendlyNeighbours;

public class Neighbour { 
    private String flatNumber;
    private boolean active;

    public Neighbour(String flatNumber, boolean active) {
        if (flatNumber == null || flatNumber.isBlank()) {
            throw new IllegalArgumentException("Flat number cannot be empty");
        }
        this.flatNumber = flatNumber;
        this.active = active;
    }

    public void update(String flatNumber, boolean active) {
        if (flatNumber == null || flatNumber.isBlank()) {
            throw new IllegalArgumentException("Flat number cannot be empty");
        }
        this.flatNumber = flatNumber;
        this.active = active;
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public boolean isActive() {
        return active;
    }
}
