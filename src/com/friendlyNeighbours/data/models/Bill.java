package com.friendlyNeighbours.data.models;

import com.friendlyNeighbours.exceptions.AppException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;

public class Bill implements Serializable {
    private final BillType type;
    private final String label;
    private final YearMonth month;
    private final SplitMethod method;
    private final BigDecimal figure;
    private final BigDecimal rate;

    public Bill(BillType type, String label, YearMonth month, SplitMethod method,
                BigDecimal figure, BigDecimal rate) {
        if (type == null || method == null || month == null || label == null || label.isBlank()) {
            throw new AppException("Bill details cannot be empty");
        }
        if (figure == null || figure.signum() <= 0) {
            throw new AppException("Amounts must be above zero");
        }
        if (method == SplitMethod.BY_USAGE && (rate == null || rate.signum() <= 0)) {
            throw new AppException("Cost per unit must be above zero");
        }
        this.type = type;
        this.label = label;
        this.month = month;
        this.method = method;
        this.figure = figure;
        this.rate = rate;
    }

    public BillType getType() { return type; }
    public String getLabel() { return label; }
    public YearMonth getMonth() { return month; }
    public SplitMethod getMethod() { return method; }
    public BigDecimal getFigure() { return figure; }
    public BigDecimal getRate() { return rate; }
}

