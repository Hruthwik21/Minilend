package com.minilend.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * NBFCs: higher base rates but far more lenient underwriting — the typical
 * partner for thin-file / lower-credit-score borrowers, smaller ticket
 * sizes, and commonly quote on a flat-rate basis.
 */
public class NbfcLender extends Lender {

    private static final BigDecimal MAX_LOAN_AMOUNT = new BigDecimal("300000");

    public NbfcLender(String name, String licenseNumber, BigDecimal baseInterestRate) {
        super(name, licenseNumber, baseInterestRate);
    }

    @Override
    public String getLenderType() {
        return "NBFC";
    }

    @Override
    public InterestType getDefaultInterestType() {
        return InterestType.FLAT;
    }

    @Override
    public BigDecimal quoteRateFor(int borrowerCreditScore) {
        BigDecimal riskPremium;
        if (borrowerCreditScore >= 700) {
            riskPremium = new BigDecimal("1.0");
        } else if (borrowerCreditScore >= 600) {
            riskPremium = new BigDecimal("2.5");
        } else {
            riskPremium = new BigDecimal("5.0");
        }
        return baseInterestRate.add(riskPremium).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMaxLoanAmount() {
        return MAX_LOAN_AMOUNT;
    }
}
