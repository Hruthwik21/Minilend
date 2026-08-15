package com.minilend.model;

/**
 * Lifecycle states of a loan application, from submission through to closure.
 */
public enum LoanStatus {
    APPLIED,
    OFFERED,
    APPROVED,
    DISBURSED,
    ACTIVE,
    CLOSED,
    REJECTED,
    DEFAULTED
}
