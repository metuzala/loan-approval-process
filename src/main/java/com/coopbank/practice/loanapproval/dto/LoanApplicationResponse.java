package com.coopbank.practice.loanapproval.dto;

import com.coopbank.practice.loanapproval.enums.LoanStatus;
import com.coopbank.practice.loanapproval.enums.RejectionReason;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanApplicationResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String personalCode;
    private Integer loanPeriodMonths;
    private BigDecimal interestMargin;
    private BigDecimal baseInterestRate;
    private BigDecimal loanAmount;
    private LocalDate firstPaymentDate;
    private LoanStatus status;
    private RejectionReason rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}