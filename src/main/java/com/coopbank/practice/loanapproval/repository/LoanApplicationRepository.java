package com.coopbank.practice.loanapproval.repository;

import com.coopbank.practice.loanapproval.entity.LoanApplication;
import com.coopbank.practice.loanapproval.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    boolean existsByPersonalCodeAndStatusIn(String personalCode, Collection<LoanStatus> statuses);
    List<LoanApplication> findAllByOrderByIdDesc();
}
