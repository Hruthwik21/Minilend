package com.minilend.repository;

import com.minilend.model.CreditLine;

import java.util.Optional;

public interface CreditLineRepository {

    CreditLine save(CreditLine creditLine);

    Optional<CreditLine> findById(String id);

    Optional<CreditLine> findByBorrowerId(String borrowerId);
}
