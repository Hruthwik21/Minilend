-- MiniLend PostgreSQL schema

CREATE TABLE IF NOT EXISTS borrowers (
    id              UUID PRIMARY KEY,
    name            VARCHAR(120) NOT NULL,
    phone           VARCHAR(20) NOT NULL,
    email           VARCHAR(120),
    pan_number      VARCHAR(20) NOT NULL UNIQUE,
    credit_score    INTEGER NOT NULL CHECK (credit_score BETWEEN 300 AND 900),
    monthly_income  NUMERIC(14,2) NOT NULL,
    kyc_verified    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS lenders (
    id                  UUID PRIMARY KEY,
    name                VARCHAR(120) NOT NULL,
    license_number      VARCHAR(60) NOT NULL UNIQUE,
    lender_type         VARCHAR(20) NOT NULL CHECK (lender_type IN ('BANK', 'NBFC')),
    base_interest_rate  NUMERIC(5,2) NOT NULL,
    max_loan_amount     NUMERIC(14,2) NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS loan_service_providers (
    id                  UUID PRIMARY KEY,
    name                VARCHAR(120) NOT NULL,
    commission_rate     NUMERIC(5,2) NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS lsp_lender_partnerships (
    lsp_id      UUID NOT NULL REFERENCES loan_service_providers(id),
    lender_id   UUID NOT NULL REFERENCES lenders(id),
    PRIMARY KEY (lsp_id, lender_id)
);

CREATE TABLE IF NOT EXISTS loan_applications (
    id                  UUID PRIMARY KEY,
    borrower_id         UUID NOT NULL REFERENCES borrowers(id),
    requested_amount    NUMERIC(14,2) NOT NULL,
    tenure_months       INTEGER NOT NULL,
    purpose             VARCHAR(200),
    status              VARCHAR(20) NOT NULL,
    applied_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS loan_offers (
    id                  UUID PRIMARY KEY,
    application_id      UUID NOT NULL REFERENCES loan_applications(id),
    lender_id           UUID NOT NULL REFERENCES lenders(id),
    approved_amount     NUMERIC(14,2) NOT NULL,
    interest_rate       NUMERIC(5,2) NOT NULL,
    interest_type       VARCHAR(20) NOT NULL CHECK (interest_type IN ('FLAT', 'REDUCING_BALANCE')),
    tenure_months       INTEGER NOT NULL,
    emi_amount          NUMERIC(14,2) NOT NULL,
    status              VARCHAR(20) NOT NULL,
    valid_till          TIMESTAMP NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS credit_lines (
    id                  UUID PRIMARY KEY,
    borrower_id         UUID NOT NULL REFERENCES borrowers(id),
    lender_id           UUID NOT NULL REFERENCES lenders(id),
    sanctioned_limit    NUMERIC(14,2) NOT NULL,
    utilized_amount     NUMERIC(14,2) NOT NULL DEFAULT 0,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS repayments (
    id                  UUID PRIMARY KEY,
    loan_offer_id       UUID NOT NULL REFERENCES loan_offers(id),
    amount_due          NUMERIC(14,2) NOT NULL,
    amount_paid         NUMERIC(14,2) NOT NULL DEFAULT 0,
    due_date            DATE NOT NULL,
    paid_at             TIMESTAMP,
    status              VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS transactions (
    id                  UUID PRIMARY KEY,
    type                VARCHAR(30) NOT NULL,
    amount              NUMERIC(14,2) NOT NULL,
    reference_id        UUID NOT NULL,
    description         VARCHAR(255),
    created_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_loan_applications_borrower ON loan_applications(borrower_id);
CREATE INDEX IF NOT EXISTS idx_loan_offers_application ON loan_offers(application_id);
CREATE INDEX IF NOT EXISTS idx_repayments_loan_offer ON repayments(loan_offer_id);
CREATE INDEX IF NOT EXISTS idx_credit_lines_borrower ON credit_lines(borrower_id);
