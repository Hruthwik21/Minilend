package com.minilend.repository;

import com.minilend.model.Transaction;

import java.util.List;

/**
 * Repository pattern: abstracts persistence for the immutable transaction
 * ledger. Kept separate from LoanRepository since transactions are an
 * append-only log shared by both term loans and credit-line activity.
 */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    List<Transaction> findByReferenceId(String referenceId);

    List<Transaction> findAll();
}
