package com.minilend.repository.impl;

import com.minilend.model.Borrower;
import com.minilend.repository.BorrowerRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryBorrowerRepository implements BorrowerRepository {

    private final Map<String, Borrower> store = new ConcurrentHashMap<>();

    @Override
    public Borrower save(Borrower borrower) {
        store.put(borrower.getId(), borrower);
        return borrower;
    }

    @Override
    public Optional<Borrower> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Borrower> findAll() {
        return new ArrayList<>(store.values());
    }
}
