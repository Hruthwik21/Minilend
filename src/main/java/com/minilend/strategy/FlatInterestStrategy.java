package com.minilend.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Flat-rate interest: interest is computed once on the full original
 * principal for the entire tenure, then spread evenly across installments.
 * Typically used by NBFCs for smaller-ticket, shorter-tenure consumption loans.
 */
public class FlatInterestStrategy implements InterestStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal TWELVE = BigDecimal.valueOf(12);

    @Override
    public BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRatePct, int tenureMonths) {
        // total interest = P * (annualRate/100) * (tenureMonths/12)
        BigDecimal years = BigDecimal.valueOf(tenureMonths).divide(TWELVE, 10, RoundingMode.HALF_UP);
        return principal
                .multiply(annualRatePct.divide(HUNDRED, 10, RoundingMode.HALF_UP))
                .multiply(years)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRatePct, int tenureMonths) {
        BigDecimal totalInterest = calculateTotalInterest(principal, annualRatePct, tenureMonths);
        BigDecimal totalPayable = principal.add(totalInterest);
        return totalPayable.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
    }
}
