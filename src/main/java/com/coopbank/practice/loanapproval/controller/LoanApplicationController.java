package com.coopbank.practice.loanapproval.controller;

import com.coopbank.practice.loanapproval.dto.CreateLoanApplicationRequest;
import com.coopbank.practice.loanapproval.dto.LoanApplicationResponse;
import com.coopbank.practice.loanapproval.entity.LoanApplication;
import com.coopbank.practice.loanapproval.mapper.LoanApplicationMapper;
import com.coopbank.practice.loanapproval.service.LoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loan-applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;
    private final LoanApplicationMapper loanApplicationMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse create(@Valid @RequestBody CreateLoanApplicationRequest request) {
        LoanApplication loanApplication = loanApplicationService.submitApplication(request);
        return loanApplicationMapper.toResponse(loanApplication);
    }
}