package com.coopbank.practice.loanapproval.repository;

import com.coopbank.practice.loanapproval.entity.PaymentScheduleEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentScheduleRepository extends JpaRepository<PaymentScheduleEntry, Long> {
    List<PaymentScheduleEntry> findByLoanApplicationIdOrderByInstallmentNumberAsc(Long loanApplicationId);
    void deleteByLoanApplicationId(Long loanApplicationId);
}