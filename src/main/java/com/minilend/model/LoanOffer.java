package com.minilend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A concrete offer from one lender against a loan application.
 */
public class LoanOffer {

    private final String id;
    private final LoanApplication application;
    private final Lender lender;
    private final BigDecimal approvedAmount;
    private final BigDecimal interestRate; // annual %
    private final InterestType interestType;
    private final int tenureMonths;
    private final BigDecimal emiAmount;
    private final LocalDateTime validTill;
    private LoanStatus status;

    public LoanOffer(LoanApplication application, Lender lender, BigDecimal approvedAmount,
                      BigDecimal interestRate, InterestType interestType, int tenureMonths,
                      BigDecimal emiAmount) {
        this.id = UUID.randomUUID().toString();
        this.application = application;
        this.lender = lender;
        this.approvedAmount = approvedAmount;
        this.interestRate = interestRate;
        this.interestType = interestType;
        this.tenureMonths = tenureMonths;
        this.emiAmount = emiAmount;
        this.validTill = LocalDateTime.now().plusDays(7);
        this.status = LoanStatus.OFFERED;
    }

    public String getId() {
        return id;
    }

    public LoanApplication getApplication() {
        return application;
    }

    public Lender getLender() {
        return lender;
    }

    public BigDecimal getApprovedAmount() {
        return approvedAmount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public InterestType getInterestType() {
        return interestType;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public BigDecimal getEmiAmount() {
        return emiAmount;
    }

    public LocalDateTime getValidTill() {
        return validTill;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalPayable() {
        return emiAmount.multiply(BigDecimal.valueOf(tenureMonths));
    }

    @Override
    public String toString() {
        return String.format("LoanOffer[lender=%s, amount=%s, rate=%s%%, type=%s, emi=%s/mo]",
                lender.getName(), approvedAmount, interestRate, interestType, emiAmount);
    }
}
