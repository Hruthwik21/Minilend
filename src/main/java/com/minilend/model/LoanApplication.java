package com.minilend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A borrower's request for credit. Accumulates one LoanOffer per lender
 * that chooses to underwrite it.
 */
public class LoanApplication {

    private final String id;
    private final Borrower borrower;
    private final BigDecimal requestedAmount;
    private final int tenureMonths;
    private final String purpose;
    private final LocalDateTime appliedAt;
    private final List<LoanOffer> offers;
    private LoanStatus status;

    public LoanApplication(Borrower borrower, BigDecimal requestedAmount, int tenureMonths, String purpose) {
        this.id = UUID.randomUUID().toString();
        this.borrower = borrower;
        this.requestedAmount = requestedAmount;
        this.tenureMonths = tenureMonths;
        this.purpose = purpose;
        this.appliedAt = LocalDateTime.now();
        this.offers = new ArrayList<>();
        this.status = LoanStatus.APPLIED;
    }

    public void addOffer(LoanOffer offer) {
        offers.add(offer);
        this.status = LoanStatus.OFFERED;
    }

    public String getId() {
        return id;
    }

    public Borrower getBorrower() {
        return borrower;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public List<LoanOffer> getOffers() {
        return offers;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }
}
