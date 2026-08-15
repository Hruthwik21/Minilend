package com.minilend.repository;

import com.minilend.model.Borrower;

import java.util.List;
import java.util.Optional;

/**
 * Repository pattern: abstracts persistence for Borrower so services depend
 * on this contract, not on a specific storage technology. Swappable between
 * an in-memory implementation (used in the demo / tests) and a JDBC-backed
 * implementation (used in production against PostgreSQL).
 */
public interface BorrowerRepository {

    Borrower save(Borrower borrower);

    Optional<Borrower> findById(String id);

    List<Borrower> findAll();
}
