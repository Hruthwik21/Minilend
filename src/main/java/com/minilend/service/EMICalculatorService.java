package com.minilend.service;

import com.minilend.factory.LoanFactory;
import com.minilend.model.InterestType;
import com.minilend.strategy.InterestStrategy;

import java.math.BigDecimal;

/**
 * Thin service wrapper exposing EMI/interest calculations to callers (e.g.
 * the API layer) without them needing to know about the underlying
 * Strategy pattern wiring in LoanFactory.
 */
public class EMICalculatorService {

    public BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRatePct,
                                    int tenureMonths, InterestType interestType) {
        InterestStrategy strategy = LoanFactory.strategyFor(interestType);
        return strategy.calculateEMI(principal, annualRatePct, tenureMonths);
    }

    public BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRatePct,
                                              int tenureMonths, InterestType interestType) {
        InterestStrategy strategy = LoanFactory.strategyFor(interestType);
        return strategy.calculateTotalInterest(principal, annualRatePct, tenureMonths);
    }
}
