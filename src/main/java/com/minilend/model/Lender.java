package com.minilend.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Abstract base for any credit-providing institution on the marketplace.
 * Concrete lender types (Bank, NBFC) differ in risk appetite, base interest
 * rate and the interest computation method they typically offer — captured
 * here through polymorphism rather than conditional branching in the
 * marketplace logic.
 */
public abstract class Lender {

    protected final String id;
    protected final String name;
    protected final String licenseNumber;
    protected final BigDecimal baseInterestRate; // annual %, e.g. 12.5

    protected Lender(String name, String licenseNumber, BigDecimal baseInterestRate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.licenseNumber = licenseNumber;
        this.baseInterestRate = baseInterestRate;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public BigDecimal getBaseInterestRate() {
        return baseInterestRate;
    }

    /** Human-readable lender category, e.g. "Bank" or "NBFC". */
    public abstract String getLenderType();

    /** Default interest computation method this lender underwrites with. */
    public abstract InterestType getDefaultInterestType();

    /**
     * Risk-adjusted interest rate offered to a specific borrower.
     * Lower credit score -> higher rate; subclasses tune the risk premium.
     */
    public abstract BigDecimal quoteRateFor(int borrowerCreditScore);

    /** Maximum amount this lender is willing to underwrite in one loan. */
    public abstract BigDecimal getMaxLoanAmount();

    @Override
    public String toString() {
        return getLenderType() + "{name='" + name + "', baseRate=" + baseInterestRate + "%}";
    }
}
