package com.minilend.repository.impl;

import com.minilend.model.Transaction;
import com.minilend.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final Map<String, Transaction> store = new ConcurrentHashMap<>();

    @Override
    public Transaction save(Transaction transaction) {
        store.put(transaction.getId(), transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByReferenceId(String referenceId) {
        return store.values().stream()
                .filter(t -> t.getReferenceId().equals(referenceId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(store.values());
    }
}
