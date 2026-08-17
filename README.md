# MiniLend

A digital lending marketplace simulator — modelling the DLA (Digital Lending
App) → LSP (Loan Service Provider) → Lender (Bank/NBFC) flow, multi-lender
offer generation, and a "credit line on UPI" style spend/repay cycle.

Built as a portfolio project focused on **OOP design, class modelling, and
system design** — the emphasis is on how the domain is modelled and how the
pieces are wired together, not on UI polish.

## What it does

- **Embedded credit**: a borrower applies once, and every lender partnered
  with the LSP quotes an offer. Offers are ranked by true total cost (not
  headline rate), the borrower accepts one, and a repayment schedule is
  generated and can be paid down installment by installment.
- **Consumption credit**: a revolving credit-line-on-UPI facility — sanction
  a limit once, simulate UPI spends against it, repay to free the limit
  back up. Every movement is recorded on an immutable transaction ledger.

## Tech stack

- **Java 17** — core language, OOP design
- **Maven** — build
- **PostgreSQL** — schema in `schema.sql`; `JdbcLoanRepository` shows the
  production data-access pattern
- **JDK `HttpServer`** — minimal REST layer (`com.minilend.api.ApiServer`),
  zero extra runtime deps for the demo
- **Jackson** (declared in `pom.xml`) — for when JSON (de)serialization is
  wired up beyond the hand-built responses currently in `ApiServer`

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| Strategy | `strategy/InterestStrategy` | Swap flat vs reducing-balance EMI math without touching callers |
| Factory | `factory/LoanFactory` | Centralize offer construction (rate lookup + EMI calc) in one place |
| Observer | `observer/LoanEventPublisher` | Decouple lending events from notification side-effects |
| Repository / Dependency Inversion | `repository/*` | Services depend on interfaces; storage (in-memory vs JDBC/Postgres) is swappable |

See [`DESIGN.md`](DESIGN.md) for the full write-up: class responsibilities,
design rationale, EMI formula, and known extension points.

## Project structure

```
src/main/java/com/minilend/
├── model/        Borrower, Lender (+ BankLender, NbfcLender), LoanApplication,
│                 LoanOffer, CreditLine, Repayment, Transaction, enums
├── strategy/      InterestStrategy, FlatInterestStrategy, ReducingBalanceInterestStrategy
├── factory/       LoanFactory
├── observer/      LoanEventListener, LoanEventPublisher, ConsoleNotificationListener
├── service/       LoanMarketplaceService, CreditLineService, EligibilityService, EMICalculatorService
├── repository/    Repository interfaces + impl/ (in-memory) + jdbc/ (PostgreSQL)
├── api/           ApiServer (REST layer)
└── Main.java      Runnable end-to-end console demo
schema.sql          PostgreSQL schema
```

## Running it

```bash
mvn compile exec:java -Dexec.mainClass=com.minilend.Main
```
Runs entirely in-memory — no database needed. Walks through both product
lines end to end (multi-offer term loan + credit-line spend/repay) and
prints notifications as they fire.

```bash
mvn compile exec:java -Dexec.mainClass=com.minilend.api.ApiServer
```
Starts the REST layer on `:8080`:
```
POST /applications                          # apply, get ranked offers back
GET  /applications/{id}                     # view an application
POST /applications/{id}/accept?offerId=...  # accept an offer, get repayment schedule
GET  /health
```

To use the PostgreSQL path: create a `minilend` database, run `schema.sql`
against it, set `MINILEND_DB_URL` / `MINILEND_DB_USER` / `MINILEND_DB_PASSWORD`,
and wire `JdbcLoanRepository` in place of the in-memory implementation.

## Status
Core marketplace, credit-line product, and REST layer complete. See
`DESIGN.md` §6 for documented extension points (JDBC read-side rehydration,
JSON request parsing, auth).
