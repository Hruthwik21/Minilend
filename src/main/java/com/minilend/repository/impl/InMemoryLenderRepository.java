package com.minilend.repository.impl;

import com.minilend.model.Lender;
import com.minilend.repository.LenderRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLenderRepository implements LenderRepository {

    private final Map<String, Lender> store = new ConcurrentHashMap<>();

    @Override
    public Lender save(Lender lender) {
        store.put(lender.getId(), lender);
        return lender;
    }

    @Override
    public Optional<Lender> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Lender> findAll() {
        return new ArrayList<>(store.values());
    }
}
