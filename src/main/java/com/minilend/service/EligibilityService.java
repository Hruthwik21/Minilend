package com.minilend.service;

import com.minilend.model.Borrower;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates underwriting eligibility rules independent of any specific
 * lender - a coarse pre-check the marketplace runs before soliciting offers
 * from individual lenders (who then apply their own, stricter rules).
 */
public class EligibilityService {

    private static final int MIN_CREDIT_SCORE = 550;
    private static final BigDecimal MIN_MONTHLY_INCOME = new BigDecimal("15000");

    public EligibilityResult evaluate(Borrower borrower, BigDecimal requestedAmount) {
        List<String> reasons = new ArrayList<>();

        if (!borrower.isKycVerified()) {
            reasons.add("KYC not verified");
        }
        if (borrower.getCreditScore() < MIN_CREDIT_SCORE) {
            reasons.add("Credit score below minimum threshold of " + MIN_CREDIT_SCORE);
        }
        if (borrower.getMonthlyIncome().compareTo(MIN_MONTHLY_INCOME) < 0) {
            reasons.add("Monthly income below minimum threshold of " + MIN_MONTHLY_INCOME);
        }

        // Requested EMI-to-income sanity check (rough affordability heuristic):
        // reject if the requested amount alone exceeds 10x monthly income.
        BigDecimal maxReasonableAmount = borrower.getMonthlyIncome().multiply(BigDecimal.TEN);
        if (requestedAmount.compareTo(maxReasonableAmount) > 0) {
            reasons.add("Requested amount too high relative to income");
        }

        return new EligibilityResult(reasons.isEmpty(), reasons);
    }

    public record EligibilityResult(boolean eligible, List<String> reasons) {
    }
}
