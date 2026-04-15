package com.coopbank.practice.loanapproval.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentScheduleEntryResponse {
    private Integer installmentNumber;
    private LocalDate paymentDate;
    private BigDecimal monthlyPayment;
    private BigDecimal principalPart;
    private BigDecimal interestPart;
    private BigDecimal remainingBalance;
}
