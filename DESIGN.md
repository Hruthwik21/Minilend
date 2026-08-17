# MiniLend — Design Document

## 1. Problem

Model a simplified version of a digital lending marketplace (the kind
super.money's JD describes): a **Loan Service Provider (LSP)** sits between
**Borrowers** (via a Digital Lending App) and multiple **Lenders**
(Banks/NBFCs), soliciting competing offers for a loan application. Separately,
model a **credit-line-on-UPI** style revolving credit product.

Two product lines, sharing domain concepts (Borrower, Lender, Transaction)
but with genuinely different lifecycles — a term loan is applied for once,
disbursed once, and repaid on a fixed schedule; a credit line is sanctioned
once and then spent/repaid repeatedly. Modelling that distinction cleanly
(rather than forcing one class hierarchy to cover both) is the core design
decision in this project.

## 2. Package structure

```
com.minilend
├── model         Domain entities and enums (POJOs, no framework dependency)
├── strategy       Interest calculation strategies (Strategy pattern)
├── factory        LoanOffer construction (Factory pattern)
├── observer       Lending lifecycle events (Observer pattern)
├── service        Business logic / orchestration
├── repository     Persistence contracts + in-memory and JDBC implementations
├── api            Thin REST adapter (JDK HttpServer)
└── Main           Runnable end-to-end console demo
```

## 3. Domain model

| Class | Responsibility |
|---|---|
| `Borrower` | End user requesting credit |
| `Lender` (abstract) / `BankLender`, `NbfcLender` | Credit-providing institutions; differ in risk appetite, rate, default interest type, max ticket size — captured through **polymorphism**, not `if (type == BANK)` branching |
| `LoanServiceProvider` | The intermediary (LSP) that partners with lenders and orchestrates the marketplace |
| `LoanApplication` | A borrower's request; accumulates one `LoanOffer` per lender |
| `LoanOffer` | A concrete quote from one lender against an application |
| `CreditLine` | Revolving credit-line-on-UPI facility (sanctioned limit, utilized amount) |
| `Repayment` | One installment against a disbursed `LoanOffer` |
| `Transaction` | Immutable ledger entry — disbursement, repayment, credit-line spend/repay |

Design choices worth calling out:

- **`Lender` is abstract**, not an enum-tagged class. `BankLender` and
  `NbfcLender` override `quoteRateFor()`, `getDefaultInterestType()`, and
  `getMaxLoanAmount()` — each encodes real underwriting differences (banks:
  lower base rate, stricter score sensitivity, reducing-balance interest;
  NBFCs: higher rate, lenient scoring, flat interest, smaller tickets).
  Adding a new lender category means adding a subclass, not touching
  existing code (Open/Closed Principle).
- **`LoanApplication` and `CreditLine` are deliberately separate aggregates**
  with separate services (`LoanMarketplaceService` vs `CreditLineService`).
  They're not forced into a shared "Loan" superclass — their lifecycles
  (one-shot vs revolving) don't actually share behavior, only some
  referenced entities.
- **Money is `BigDecimal`, never `double`** — required for anything
  transaction-adjacent to avoid floating-point rounding errors in interest
  and repayment math.

## 4. Design patterns used, and why

### Strategy — `InterestStrategy`
`FlatInterestStrategy` and `ReducingBalanceInterestStrategy` implement a
common `calculateEMI()` / `calculateTotalInterest()` contract. The
marketplace/factory layer depends only on the interface. Adding a new
interest scheme (e.g. step-up EMI) means adding one class — nothing else
changes.

### Factory — `LoanFactory`
Centralizes the construction of a `LoanOffer`: picking the right
`InterestStrategy` for a lender's `InterestType`, pulling the lender's
risk-adjusted rate, computing the EMI. Without this, that logic would be
duplicated wherever an offer is created.

### Observer — `LoanEventPublisher` / `LoanEventListener`
Services publish lifecycle events (`onLoanDisbursed`, `onRepaymentReceived`,
`onLoanDefaulted`) without knowing who's listening. `ConsoleNotificationListener`
is the one concrete listener included (simulates an SMS/push notification
back to the borrower's DLA); swapping in a real SMS gateway or webhook
dispatcher touches only that one class.

### Repository (Dependency Inversion)
`LoanMarketplaceService` and `CreditLineService` depend on repository
**interfaces** (`LoanRepository`, `RepaymentRepository`, `TransactionRepository`,
`CreditLineRepository`), never on concrete storage. The in-memory
implementations back the demo/tests; `JdbcLoanRepository` is the
PostgreSQL-backed production implementation, showing the real
`PreparedStatement` / `try-with-resources` / `ResultSet` pattern against
`schema.sql`.

## 5. Business logic worth explaining

- **Multi-lender offer generation**: `LoanMarketplaceService.apply()` runs
  `EligibilityService` once (coarse pre-check: KYC, credit score floor,
  income-based affordability), then — if eligible — asks *every* lender
  partnered with the LSP for a quote. This is the marketplace behavior: the
  borrower sees competing offers, not one take-it-or-leave-it quote.
- **Offer ranking**: `rankedOffers()` sorts by `getTotalPayable()` (EMI ×
  tenure), not by headline interest rate — a flat-rate NBFC quote and a
  reducing-balance bank quote at the same nominal rate are not equivalent,
  so ranking has to happen post-EMI-calculation.
- **EMI formula (reducing balance)**: standard amortization,
  `EMI = P·r·(1+r)^n / ((1+r)^n − 1)`, computed with `MathContext` for
  precision, then rounded to 2dp only at the end.
- **Credit line spend/repay**: `CreditLine.spend()` throws if the amount
  exceeds the available limit; `repay()` floors utilized amount at zero.
  Every spend/repay also writes an immutable `Transaction` — the ledger is
  the source of truth, the `CreditLine.utilizedAmount` field is a
  denormalized running total for fast reads.

## 6. What's intentionally left as an extension point

- `JdbcLoanRepository`'s read-side methods (`findApplicationById`, etc.) are
  documented `UnsupportedOperationException` stubs — full rehydration
  requires joining `borrowers`/`lenders`, which would pull in
  `BorrowerRepository`/`LenderRepository`. Left as a clearly-marked TODO
  rather than faked.
- `ApiServer` uses a fixed demo borrower on `POST /applications` rather than
  parsing a JSON request body — `pom.xml` already includes Jackson for
  when that's wired up.
- No authentication/authorization layer — out of scope for a design-focused
  portfolio project.

## 7. How to run

```bash
mvn compile exec:java -Dexec.mainClass=com.minilend.Main       # console demo
mvn compile exec:java -Dexec.mainClass=com.minilend.api.ApiServer  # REST API on :8080
```

For the JDBC path: create a `minilend` Postgres database, run `schema.sql`
against it, and set `MINILEND_DB_URL` / `MINILEND_DB_USER` /
`MINILEND_DB_PASSWORD` env vars before wiring `JdbcLoanRepository` in place
of the in-memory implementation.
