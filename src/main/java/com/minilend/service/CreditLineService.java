package com.minilend.service;

import com.minilend.model.Borrower;
import com.minilend.model.CreditLine;
import com.minilend.model.Lender;
import com.minilend.model.Transaction;
import com.minilend.model.TransactionType;
import com.minilend.repository.CreditLineRepository;
import com.minilend.repository.TransactionRepository;

import java.math.BigDecimal;

/**
 * Manages the "Credit Line on UPI" product line: a revolving facility that
 * is sanctioned once and then spent down / repaid repeatedly, as opposed to
 * the fixed-tenure term loans handled by LoanMarketplaceService. This is
 * intentionally a separate service — the two products share domain
 * concepts (Borrower, Lender, Transaction) but have different lifecycles,
 * so bundling them into one god-service would violate single responsibility.
 */
public class CreditLineService {

    private final CreditLineRepository creditLineRepository;
    private final TransactionRepository transactionRepository;

    public CreditLineService(CreditLineRepository creditLineRepository,
                              TransactionRepository transactionRepository) {
        this.creditLineRepository = creditLineRepository;
        this.transactionRepository = transactionRepository;
    }

    public CreditLine sanction(Borrower borrower, Lender lender, BigDecimal limit) {
        CreditLine creditLine = new CreditLine(borrower, lender, limit);
        creditLineRepository.save(creditLine);
        return creditLine;
    }

    /** Simulates a UPI spend against the credit line (e.g. a merchant payment). */
    public void spend(CreditLine creditLine, BigDecimal amount, String merchant) {
        creditLine.spend(amount);
        creditLineRepository.save(creditLine);

        Transaction txn = new Transaction(TransactionType.CREDIT_LINE_SPEND, amount,
                creditLine.getId(), "UPI spend at " + merchant);
        transactionRepository.save(txn);
    }

    /** Repays part or all of the utilized amount, freeing up the limit again. */
    public void repay(CreditLine creditLine, BigDecimal amount) {
        creditLine.repay(amount);
        creditLineRepository.save(creditLine);

        Transaction txn = new Transaction(TransactionType.CREDIT_LINE_REPAYMENT, amount,
                creditLine.getId(), "Credit line repayment");
        transactionRepository.save(txn);
    }
}
