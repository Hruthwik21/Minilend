package com.minilend.repository;

import com.minilend.model.Repayment;

import java.util.List;
import java.util.Optional;

public interface RepaymentRepository {

    Repayment save(Repayment repayment);

    Optional<Repayment> findById(String id);

    List<Repayment> findByLoanOfferId(String loanOfferId);
}
