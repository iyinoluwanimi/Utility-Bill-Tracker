package com.friendlyNeighbours;

import java.time.YearMonth;

public class ElectricityBill {
    private YearMonth month;
    private float totalUnits;
    private float costPerUnit;

    public ElectricityBill(YearMonth month, float totalUnits, float costPerUnit) {

        if (month == null) {
            throw new IllegalArgumentException("Month cannot be null");
        }

        if (totalUnits < 0 || costPerUnit < 0) {
            throw new IllegalArgumentException("Units and cost cannot be negative");
        }

        this.month = month;
        this.totalUnits = totalUnits;
        this.costPerUnit = costPerUnit;
    }

    public float total() {
        return totalUnits * costPerUnit;
    }
}