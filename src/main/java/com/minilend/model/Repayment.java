package com.minilend.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A single installment / repayment record against a disbursed LoanOffer.
 */
public class Repayment {

    private final String id;
    private final LoanOffer loanOffer;
    private final BigDecimal amountDue;
    private BigDecimal amountPaid;
    private final LocalDate dueDate;
    private LocalDateTime paidAt;
    private RepaymentStatus status;

    public Repayment(LoanOffer loanOffer, BigDecimal amountDue, LocalDate dueDate) {
        this.id = UUID.randomUUID().toString();
        this.loanOffer = loanOffer;
        this.amountDue = amountDue;
        this.amountPaid = BigDecimal.ZERO;
        this.dueDate = dueDate;
        this.status = RepaymentStatus.PENDING;
    }

    public void recordPayment(BigDecimal amount) {
        this.amountPaid = this.amountPaid.add(amount);
        this.paidAt = LocalDateTime.now();
        this.status = amountPaid.compareTo(amountDue) >= 0
                ? RepaymentStatus.PAID
                : RepaymentStatus.PARTIALLY_PAID;
    }

    public String getId() {
        return id;
    }

    public LoanOffer getLoanOffer() {
        return loanOffer;
    }

    public BigDecimal getAmountDue() {
        return amountDue;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public RepaymentStatus getStatus() {
        return status;
    }
}
