package com.minilend.observer;

import com.minilend.model.LoanOffer;
import com.minilend.model.Repayment;

import java.util.ArrayList;
import java.util.List;

/**
 * The "subject" in the Observer pattern — services publish lending events
 * here and every registered listener is notified. Decouples core lending
 * logic (RepaymentService, CreditLineService, ...) from notification
 * concerns.
 */
public class LoanEventPublisher {

    private final List<LoanEventListener> listeners = new ArrayList<>();

    public void subscribe(LoanEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(LoanEventListener listener) {
        listeners.remove(listener);
    }

    public void publishLoanDisbursed(LoanOffer offer) {
        for (LoanEventListener listener : listeners) {
            listener.onLoanDisbursed(offer);
        }
    }

    public void publishRepaymentReceived(Repayment repayment) {
        for (LoanEventListener listener : listeners) {
            listener.onRepaymentReceived(repayment);
        }
    }

    public void publishLoanDefaulted(LoanOffer offer) {
        for (LoanEventListener listener : listeners) {
            listener.onLoanDefaulted(offer);
        }
    }
}
