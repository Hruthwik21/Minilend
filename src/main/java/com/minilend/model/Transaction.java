package com.minilend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * An immutable ledger entry recording money movement in the system —
 * disbursements, term-loan repayments, and credit-line spend/repay events.
 */
public class Transaction {

    private final String id;
    private final TransactionType type;
    private final BigDecimal amount;
    private final String referenceId; // loanOfferId or creditLineId
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(TransactionType type, BigDecimal amount, String referenceId, String description) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.referenceId = referenceId;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s (ref=%s) - %s", timestamp, type, amount, referenceId, description);
    }
}
