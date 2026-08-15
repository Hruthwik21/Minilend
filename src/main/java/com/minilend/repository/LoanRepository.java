package com.minilend.repository;

import com.minilend.model.LoanApplication;
import com.minilend.model.LoanOffer;

import java.util.List;
import java.util.Optional;

public interface LoanRepository {

    LoanApplication saveApplication(LoanApplication application);

    Optional<LoanApplication> findApplicationById(String id);

    List<LoanApplication> findApplicationsByBorrowerId(String borrowerId);

    LoanOffer saveOffer(LoanOffer offer);

    Optional<LoanOffer> findOfferById(String id);

    List<LoanOffer> findOffersByApplicationId(String applicationId);
}
