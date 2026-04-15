package com.coopbank.practice.loanapproval.dto;

import com.coopbank.practice.loanapproval.enums.RejectionReason;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectLoanRequest {
    @NotNull
    private RejectionReason rejectionReason;
}
