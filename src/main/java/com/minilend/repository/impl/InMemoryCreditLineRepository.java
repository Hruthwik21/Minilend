package com.minilend.repository.impl;

import com.minilend.model.CreditLine;
import com.minilend.repository.CreditLineRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCreditLineRepository implements CreditLineRepository {

    private final Map<String, CreditLine> store = new ConcurrentHashMap<>();

    @Override
    public CreditLine save(CreditLine creditLine) {
        store.put(creditLine.getId(), creditLine);
        return creditLine;
    }

    @Override
    public Optional<CreditLine> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<CreditLine> findByBorrowerId(String borrowerId) {
        return store.values().stream()
                .filter(cl -> cl.getBorrower().getId().equals(borrowerId))
                .findFirst();
    }
}
