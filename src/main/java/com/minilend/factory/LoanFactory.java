package com.minilend.factory;

import com.minilend.model.InterestType;
import com.minilend.model.Lender;
import com.minilend.model.LoanApplication;
import com.minilend.model.LoanOffer;
import com.minilend.strategy.FlatInterestStrategy;
import com.minilend.strategy.InterestStrategy;
import com.minilend.strategy.ReducingBalanceInterestStrategy;

import java.math.BigDecimal;

/**
 * Factory pattern: centralizes the construction of a LoanOffer, including
 * choosing the correct InterestStrategy for the lender's interest type and
 * computing the EMI. Keeps offer-creation logic in one place instead of
 * scattered across callers.
 */
public final class LoanFactory {

    private LoanFactory() {
    }

    public static InterestStrategy strategyFor(InterestType type) {
        return switch (type) {
            case FLAT -> new FlatInterestStrategy();
            case REDUCING_BALANCE -> new ReducingBalanceInterestStrategy();
        };
    }

    /**
     * Builds a LoanOffer for the given application from the given lender,
     * quoting the lender's risk-adjusted rate and computing EMI via the
     * appropriate interest strategy.
     */
    public static LoanOffer createOffer(LoanApplication application, Lender lender) {
        BigDecimal approvedAmount = application.getRequestedAmount().min(lender.getMaxLoanAmount());
        BigDecimal rate = lender.quoteRateFor(application.getBorrower().getCreditScore());
        InterestType interestType = lender.getDefaultInterestType();
        InterestStrategy strategy = strategyFor(interestType);

        BigDecimal emi = strategy.calculateEMI(approvedAmount, rate, application.getTenureMonths());

        return new LoanOffer(application, lender, approvedAmount, rate, interestType,
                application.getTenureMonths(), emi);
    }
}
