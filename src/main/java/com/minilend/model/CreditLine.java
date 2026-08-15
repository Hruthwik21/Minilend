package com.minilend.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A revolving "credit line on UPI" style facility: sanctioned once,
 * spent down and replenished repeatedly as the borrower transacts and repays,
 * rather than a fixed-tenure term loan.
 */
public class CreditLine {

    private final String id;
    private final Borrower borrower;
    private final Lender lender;
    private final BigDecimal sanctionedLimit;
    private BigDecimal utilizedAmount;
    private boolean active;

    public CreditLine(Borrower borrower, Lender lender, BigDecimal sanctionedLimit) {
        this.id = UUID.randomUUID().toString();
        this.borrower = borrower;
        this.lender = lender;
        this.sanctionedLimit = sanctionedLimit;
        this.utilizedAmount = BigDecimal.ZERO;
        this.active = true;
    }

    public BigDecimal getAvailableLimit() {
        return sanctionedLimit.subtract(utilizedAmount);
    }

    public void spend(BigDecimal amount) {
        if (!active) {
            throw new IllegalStateException("Credit line is not active");
        }
        if (amount.compareTo(getAvailableLimit()) > 0) {
            throw new IllegalArgumentException("Spend amount exceeds available limit");
        }
        utilizedAmount = utilizedAmount.add(amount);
    }

    public void repay(BigDecimal amount) {
        BigDecimal newUtilized = utilizedAmount.subtract(amount);
        this.utilizedAmount = newUtilized.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newUtilized;
    }

    public String getId() {
        return id;
    }

    public Borrower getBorrower() {
        return borrower;
    }

    public Lender getLender() {
        return lender;
    }

    public BigDecimal getSanctionedLimit() {
        return sanctionedLimit;
    }

    public BigDecimal getUtilizedAmount() {
        return utilizedAmount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
