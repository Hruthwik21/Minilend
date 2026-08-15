package com.minilend.model;

/**
 * Interest computation method offered by a lender.
 * FLAT     - interest charged on the full original principal for the entire tenure.
 * REDUCING - interest charged only on the outstanding principal (amortizing).
 */
public enum InterestType {
    FLAT,
    REDUCING_BALANCE
}
