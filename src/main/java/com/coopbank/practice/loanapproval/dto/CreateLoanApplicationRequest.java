package com.coopbank.practice.loanapproval.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateLoanApplicationRequest {

    @NotBlank
    @Size(max = 32)
    private String firstName;

    @NotBlank
    @Size(max = 32)
    private String lastName;

    @NotBlank
    @Size(min = 11, max = 11)
    private String personalCode;

    @NotNull
    @Min(6)
    @Max(360)
    private Integer loanPeriodMonths;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal interestMargin;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal baseInterestRate;

    @NotNull
    @DecimalMin(value = "5000.0", inclusive = true)
    private BigDecimal loanAmount;
}