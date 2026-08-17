package com.minilend.service;

import com.minilend.factory.LoanFactory;
import com.minilend.model.*;
import com.minilend.observer.LoanEventPublisher;
import com.minilend.repository.LoanRepository;
import com.minilend.repository.RepaymentRepository;
import com.minilend.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The core marketplace orchestrator — this is the "LSP" role in the
 * DLA -> LSP -> Lender chain. It ties together eligibility checking,
 * multi-lender offer generation (via the Factory), offer acceptance and
 * disbursement, and publishes lifecycle events (via the Observer) without
 * owning any of that logic itself.
 *
 * Depends only on repository interfaces (Dependency Inversion) so the
 * storage backend (in-memory today, JDBC/PostgreSQL in production) can be
 * swapped without changing this class.
 */
public class LoanMarketplaceService {

    private final LoanServiceProvider lsp;
    private final EligibilityService eligibilityService;
    private final LoanRepository loanRepository;
    private final RepaymentRepository repaymentRepository;
    private final TransactionRepository transactionRepository;
    private final LoanEventPublisher eventPublisher;

    public LoanMarketplaceService(LoanServiceProvider lsp,
                                   EligibilityService eligibilityService,
                                   LoanRepository loanRepository,
                                   RepaymentRepository repaymentRepository,
                                   TransactionRepository transactionRepository,
                                   LoanEventPublisher eventPublisher) {
        this.lsp = lsp;
        this.eligibilityService = eligibilityService;
        this.loanRepository = loanRepository;
        this.repaymentRepository = repaymentRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Submits a new application, runs eligibility, and — if eligible —
     * requests a quote from every lender partnered with this LSP, storing
     * the resulting offers on the application (marketplace behaviour: the
     * borrower sees competing offers, not just one).
     */
    public LoanApplication apply(Borrower borrower, BigDecimal amount, int tenureMonths, String purpose) {
        LoanApplication application = new LoanApplication(borrower, amount, tenureMonths, purpose);
        loanRepository.saveApplication(application);

        EligibilityService.EligibilityResult result =
                eligibilityService.evaluate(borrower, amount);
        if (!result.eligible()) {
            application.setStatus(LoanStatus.REJECTED);
            return application;
        }

        application.setStatus(LoanStatus.UNDER_REVIEW);
        for (Lender lender : lsp.getPartneredLenders()) {
            LoanOffer offer = LoanFactory.createOffer(application, lender);
            application.addOffer(offer);
            loanRepository.saveOffer(offer);
        }
        return application;
    }

    /** Offers sorted cheapest-first by total amount payable — what a borrower would compare. */
    public List<LoanOffer> rankedOffers(LoanApplication application) {
        return application.getOffers().stream()
                .sorted(Comparator.comparing(LoanOffer::getTotalPayable))
                .collect(Collectors.toList());
    }

    /**
     * Borrower accepts one offer. Rejects the rest, disburses the accepted
     * one, generates its repayment schedule, and notifies listeners.
     */
    public List<Repayment> acceptOffer(LoanApplication application, LoanOffer acceptedOffer) {
        for (LoanOffer offer : application.getOffers()) {
            offer.setStatus(offer == acceptedOffer ? LoanStatus.APPROVED : LoanStatus.REJECTED);
        }

        acceptedOffer.setStatus(LoanStatus.DISBURSED);
        application.setStatus(LoanStatus.DISBURSED);

        Transaction disbursement = new Transaction(TransactionType.DISBURSEMENT,
                acceptedOffer.getApprovedAmount(), acceptedOffer.getId(),
                "Disbursement to " + application.getBorrower().getName());
        transactionRepository.save(disbursement);

        List<Repayment> schedule = generateRepaymentSchedule(acceptedOffer);
        schedule.forEach(repaymentRepository::save);

        acceptedOffer.setStatus(LoanStatus.ACTIVE);
        application.setStatus(LoanStatus.ACTIVE);
        eventPublisher.publishLoanDisbursed(acceptedOffer);

        return schedule;
    }

    /** Builds one Repayment record per month at the offer's fixed EMI amount. */
    private List<Repayment> generateRepaymentSchedule(LoanOffer offer) {
        return IntStream.rangeClosed(1, offer.getTenureMonths())
                .mapToObj(month -> new Repayment(offer, offer.getEmiAmount(), LocalDate.now().plusMonths(month)))
                .collect(Collectors.toList());
    }

    /** Records a repayment against a specific installment and notifies listeners. */
    public void recordRepayment(Repayment repayment, BigDecimal amountPaid) {
        repayment.recordPayment(amountPaid);
        repaymentRepository.save(repayment);

        Transaction txn = new Transaction(TransactionType.REPAYMENT, amountPaid,
                repayment.getLoanOffer().getId(), "Repayment installment due " + repayment.getDueDate());
        transactionRepository.save(txn);

        eventPublisher.publishRepaymentReceived(repayment);
    }
}
