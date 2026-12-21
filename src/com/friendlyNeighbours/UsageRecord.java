package com.friendlyNeighbours;

public class UsageRecord {
    private float units;

    public UsageRecord(float units) {

        if (units < 0) {
            throw new IllegalArgumentException("Units cannot be negative");
        }

        this.units = units;
    }
}