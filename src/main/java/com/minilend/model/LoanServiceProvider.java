package com.minilend.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A Loan Service Provider (LSP) — the intermediary that originates and
 * services loans on behalf of one or more lenders, and earns a commission
 * on disbursed amounts. In the DLA -> LSP -> Lender chain, MiniLend's
 * marketplace service plays this coordinating role.
 */
public class LoanServiceProvider {

    private final String id;
    private final String name;
    private final BigDecimal commissionRate; // % of disbursed amount
    private final List<Lender> partneredLenders;

    public LoanServiceProvider(String name, BigDecimal commissionRate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.commissionRate = commissionRate;
        this.partneredLenders = new ArrayList<>();
    }

    public void onboardLender(Lender lender) {
        partneredLenders.add(lender);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public List<Lender> getPartneredLenders() {
        return partneredLenders;
    }
}
