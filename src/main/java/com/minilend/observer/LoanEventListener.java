package com.minilend.observer;

import com.minilend.model.LoanOffer;
import com.minilend.model.Repayment;

/**
 * Observer pattern: any component wanting to react to lending-lifecycle
 * events (e.g. sending an SMS/webhook to the borrower's DLA, updating a
 * bureau feed, triggering a collections workflow) implements this without
 * the core services needing to know about those side effects.
 */
public interface LoanEventListener {

    void onLoanDisbursed(LoanOffer offer);

    void onRepaymentReceived(Repayment repayment);

    void onLoanDefaulted(LoanOffer offer);
}
