package com.minilend.repository.impl;

import com.minilend.model.Repayment;
import com.minilend.repository.RepaymentRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryRepaymentRepository implements RepaymentRepository {

    private final Map<String, Repayment> store = new ConcurrentHashMap<>();

    @Override
    public Repayment save(Repayment repayment) {
        store.put(repayment.getId(), repayment);
        return repayment;
    }

    @Override
    public Optional<Repayment> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Repayment> findByLoanOfferId(String loanOfferId) {
        return store.values().stream()
                .filter(r -> r.getLoanOffer().getId().equals(loanOfferId))
                .collect(Collectors.toList());
    }
}
