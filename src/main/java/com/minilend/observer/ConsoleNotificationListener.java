package com.minilend.observer;

import com.minilend.model.LoanOffer;
import com.minilend.model.Repayment;

/**
 * A simple concrete listener that simulates a notification channel (e.g. an
 * SMS/push notification back to the borrower's DLA) by printing to the
 * console. In production this would be swapped for an SMS gateway client,
 * webhook dispatcher, etc. — callers of LoanEventPublisher would not change.
 */
public class ConsoleNotificationListener implements LoanEventListener {

    @Override
    public void onLoanDisbursed(LoanOffer offer) {
        System.out.printf("[NOTIFY] Loan disbursed: %s -> %s, amount=%s%n",
                offer.getLender().getName(), offer.getApplication().getBorrower().getName(),
                offer.getApprovedAmount());
    }

    @Override
    public void onRepaymentReceived(Repayment repayment) {
        System.out.printf("[NOTIFY] Repayment received: %s, amountPaid=%s, status=%s%n",
                repayment.getLoanOffer().getApplication().getBorrower().getName(),
                repayment.getAmountPaid(), repayment.getStatus());
    }

    @Override
    public void onLoanDefaulted(LoanOffer offer) {
        System.out.printf("[NOTIFY] Loan marked DEFAULTED for borrower %s (lender=%s)%n",
                offer.getApplication().getBorrower().getName(), offer.getLender().getName());
    }
}
