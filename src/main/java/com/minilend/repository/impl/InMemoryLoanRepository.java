package com.minilend.repository.impl;

import com.minilend.model.LoanApplication;
import com.minilend.model.LoanOffer;
import com.minilend.repository.LoanRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryLoanRepository implements LoanRepository {

    private final Map<String, LoanApplication> applications = new ConcurrentHashMap<>();
    private final Map<String, LoanOffer> offers = new ConcurrentHashMap<>();

    @Override
    public LoanApplication saveApplication(LoanApplication application) {
        applications.put(application.getId(), application);
        return application;
    }

    @Override
    public Optional<LoanApplication> findApplicationById(String id) {
        return Optional.ofNullable(applications.get(id));
    }

    @Override
    public List<LoanApplication> findApplicationsByBorrowerId(String borrowerId) {
        return applications.values().stream()
                .filter(a -> a.getBorrower().getId().equals(borrowerId))
                .collect(Collectors.toList());
    }

    @Override
    public LoanOffer saveOffer(LoanOffer offer) {
        offers.put(offer.getId(), offer);
        return offer;
    }

    @Override
    public Optional<LoanOffer> findOfferById(String id) {
        return Optional.ofNullable(offers.get(id));
    }

    @Override
    public List<LoanOffer> findOffersByApplicationId(String applicationId) {
        return offers.values().stream()
                .filter(o -> o.getApplication().getId().equals(applicationId))
                .collect(Collectors.toList());
    }
}
