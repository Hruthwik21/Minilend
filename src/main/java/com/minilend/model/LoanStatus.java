package com.minilend.model;

/**
 * Lifecycle states of a loan application, from submission through to closure.
 */
public enum LoanStatus {
    APPLIED,
    UNDER_REVIEW,
    OFFERED,
    APPROVED,
    DISBURSED,
    ACTIVE,
    CLOSED,
    REJECTED,
    DEFAULTED
}
