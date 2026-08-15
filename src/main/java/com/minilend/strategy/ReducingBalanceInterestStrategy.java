package com.minilend.strategy;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Reducing (amortizing) balance interest: interest is charged only on the
 * outstanding principal each period, following the standard EMI formula:
 *
 *     EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
 *
 * where r is the monthly interest rate and n is the tenure in months.
 * Typically used by banks for larger-ticket, longer-tenure loans.
 */
public class ReducingBalanceInterestStrategy implements InterestStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal TWELVE = BigDecimal.valueOf(12);
    private static final MathContext MC = new MathContext(15, RoundingMode.HALF_UP);

    @Override
    public BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRatePct, int tenureMonths) {
        BigDecimal monthlyRate = annualRatePct.divide(HUNDRED, MC).divide(TWELVE, MC);

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }

        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowN = onePlusR.pow(tenureMonths, MC);

        BigDecimal numerator = principal.multiply(monthlyRate, MC).multiply(onePlusRPowN, MC);
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE, MC);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRatePct, int tenureMonths) {
        BigDecimal emi = calculateEMI(principal, annualRatePct, tenureMonths);
        BigDecimal totalPayable = emi.multiply(BigDecimal.valueOf(tenureMonths));
        return totalPayable.subtract(principal).setScale(2, RoundingMode.HALF_UP);
    }
}
