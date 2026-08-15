package com.minilend.strategy;

import java.math.BigDecimal;

/**
 * Strategy pattern: each interest computation method (flat, reducing
 * balance, ...) implements this contract. The marketplace/service layer
 * depends only on this interface, so new interest schemes can be added
 * without touching existing lender or offer-generation logic (Open/Closed
 * Principle).
 */
public interface InterestStrategy {

    /**
     * @param principal    loan principal
     * @param annualRatePct annual interest rate as a percentage, e.g. 12.5
     * @param tenureMonths tenure in months
     * @return the fixed monthly EMI amount
     */
    BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRatePct, int tenureMonths);

    /**
     * Total interest payable over the full tenure.
     */
    BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRatePct, int tenureMonths);
}
