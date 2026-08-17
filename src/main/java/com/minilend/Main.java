package com.minilend;

import com.minilend.model.*;
import com.minilend.observer.ConsoleNotificationListener;
import com.minilend.observer.LoanEventPublisher;
import com.minilend.repository.impl.InMemoryCreditLineRepository;
import com.minilend.repository.impl.InMemoryLoanRepository;
import com.minilend.repository.impl.InMemoryRepaymentRepository;
import com.minilend.repository.impl.InMemoryTransactionRepository;
import com.minilend.service.CreditLineService;
import com.minilend.service.EligibilityService;
import com.minilend.service.LoanMarketplaceService;

import java.math.BigDecimal;
import java.util.List;

/**
 * End-to-end demo of the MiniLend marketplace, run entirely in-memory
 * (no DB required) so it can be executed straight out of the box. Walks
 * through both product lines the JD calls out:
 *
 *   1. Embedded credit  -> term-loan marketplace (LoanMarketplaceService)
 *   2. Consumption credit -> credit-line-on-UPI     (CreditLineService)
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("===== MiniLend: Digital Lending Marketplace Simulator =====\n");

        // --- Wiring: repositories, event bus, services (in-memory for the demo) ---
        LoanEventPublisher eventPublisher = new LoanEventPublisher();
        eventPublisher.subscribe(new ConsoleNotificationListener());

        LoanServiceProvider lsp = new LoanServiceProvider("MiniLend LSP", new BigDecimal("2.0"));
        Lender hdfcBank = new BankLender("HDFC Bank", "BANK-LIC-001", new BigDecimal("10.5"));
        Lender bajajNbfc = new NbfcLender("Bajaj Finserv", "NBFC-LIC-002", new BigDecimal("14.0"));
        lsp.onboardLender(hdfcBank);
        lsp.onboardLender(bajajNbfc);

        EligibilityService eligibilityService = new EligibilityService();
        LoanMarketplaceService marketplace = new LoanMarketplaceService(
                lsp, eligibilityService,
                new InMemoryLoanRepository(),
                new InMemoryRepaymentRepository(),
                new InMemoryTransactionRepository(),
                eventPublisher);

        CreditLineService creditLineService = new CreditLineService(
                new InMemoryCreditLineRepository(),
                new InMemoryTransactionRepository());

        // --- Scenario 1: Embedded credit — term loan marketplace ---
        System.out.println("--- Scenario 1: Term Loan Marketplace ---");
        Borrower borrower = new Borrower("Ananya Rao", "9876543210", "ananya@example.com",
                "ABCDE1234F", 720, new BigDecimal("60000"), true);

        LoanApplication application = marketplace.apply(borrower, new BigDecimal("150000"), 12, "Consumer electronics");
        System.out.println("Application status: " + application.getStatus());

        List<LoanOffer> offers = marketplace.rankedOffers(application);
        System.out.println("Received " + offers.size() + " offer(s):");
        offers.forEach(o -> System.out.println("  " + o));

        LoanOffer bestOffer = offers.get(0);
        System.out.println("\nBorrower accepts cheapest offer from " + bestOffer.getLender().getName());
        List<Repayment> schedule = marketplace.acceptOffer(application, bestOffer);
        System.out.println("Repayment schedule generated: " + schedule.size() + " installments of "
                + bestOffer.getEmiAmount() + " each");

        System.out.println("\nBorrower pays first installment:");
        marketplace.recordRepayment(schedule.get(0), bestOffer.getEmiAmount());

        // --- Scenario 2: Consumption credit — credit line on UPI ---
        System.out.println("\n--- Scenario 2: Credit Line on UPI ---");
        CreditLine creditLine = creditLineService.sanction(borrower, bajajNbfc, new BigDecimal("25000"));
        System.out.println("Credit line sanctioned: limit=" + creditLine.getSanctionedLimit());

        creditLineService.spend(creditLine, new BigDecimal("4500"), "BigBasket");
        System.out.println("After UPI spend of 4500 -> available limit: " + creditLine.getAvailableLimit());

        creditLineService.spend(creditLine, new BigDecimal("2000"), "Swiggy");
        System.out.println("After UPI spend of 2000 -> available limit: " + creditLine.getAvailableLimit());

        creditLineService.repay(creditLine, new BigDecimal("3000"));
        System.out.println("After repayment of 3000  -> available limit: " + creditLine.getAvailableLimit());

        System.out.println("\n===== Demo complete =====");
    }
}
