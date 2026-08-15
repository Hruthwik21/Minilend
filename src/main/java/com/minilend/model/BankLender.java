package com.minilend.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Banks: lower base rates, stricter credit-score sensitivity, higher ticket
 * sizes, and typically underwrite on a reducing-balance basis.
 */
public class BankLender extends Lender {

    private static final BigDecimal MAX_LOAN_AMOUNT = new BigDecimal("2000000");

    public BankLender(String name, String licenseNumber, BigDecimal baseInterestRate) {
        super(name, licenseNumber, baseInterestRate);
    }

    @Override
    public String getLenderType() {
        return "Bank";
    }

    @Override
    public InterestType getDefaultInterestType() {
        return InterestType.REDUCING_BALANCE;
    }

    @Override
    public BigDecimal quoteRateFor(int borrowerCreditScore) {
        BigDecimal riskPremium;
        if (borrowerCreditScore >= 750) {
            riskPremium = BigDecimal.ZERO;
        } else if (borrowerCreditScore >= 650) {
            riskPremium = new BigDecimal("1.5");
        } else {
            riskPremium = new BigDecimal("4.0");
        }
        return baseInterestRate.add(riskPremium).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMaxLoanAmount() {
        return MAX_LOAN_AMOUNT;
    }
}
