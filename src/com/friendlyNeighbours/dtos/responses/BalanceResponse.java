package com.friendlyNeighbours.dtos.responses;
import java.math.BigDecimal;

public class BalanceResponse {
    private final String name;
    private final BigDecimal outstanding;

    public BalanceResponse(String name, BigDecimal outstanding) {
        this.name = name;
        this.outstanding = outstanding;
    }

    public String getName() { return name; }
    public BigDecimal getOutstanding() { return outstanding; }
}
