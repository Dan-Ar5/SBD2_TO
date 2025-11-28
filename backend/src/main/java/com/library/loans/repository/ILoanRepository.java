package com.library.loans.repository;

import java.util.List;

import com.library.common.repository.CrudRepository;
import com.library.loans.dto.LoanDTO;
import com.library.loans.model.Loan;

public interface ILoanRepository extends CrudRepository<Loan, Long> {
    List<LoanDTO> findByUserId(long userId);

    List<Loan> findOverdueLoans();
}