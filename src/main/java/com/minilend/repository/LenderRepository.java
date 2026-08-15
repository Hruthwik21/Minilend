package com.minilend.repository;

import com.minilend.model.Lender;

import java.util.List;
import java.util.Optional;

public interface LenderRepository {

    Lender save(Lender lender);

    Optional<Lender> findById(String id);

    List<Lender> findAll();
}
