package com.coopbank.practice.loanapproval.controller;

import com.coopbank.practice.loanapproval.dto.CreateLoanApplicationRequest;
import com.coopbank.practice.loanapproval.dto.LoanApplicationResponse;
import com.coopbank.practice.loanapproval.dto.PaymentScheduleEntryResponse;
import com.coopbank.practice.loanapproval.dto.RejectLoanRequest;
import com.coopbank.practice.loanapproval.mapper.LoanApplicationMapper;
import com.coopbank.practice.loanapproval.mapper.PaymentScheduleMapper;
import com.coopbank.practice.loanapproval.service.LoanApplicationService;
import com.coopbank.practice.loanapproval.service.PaymentScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loan-applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;
    private final PaymentScheduleService paymentScheduleService;
    private final LoanApplicationMapper loanApplicationMapper;
    private final PaymentScheduleMapper paymentScheduleMapper;

    @GetMapping
    public List<LoanApplicationResponse> getAll() {
        return loanApplicationService.getAllApplications().stream()
                .map(loanApplicationMapper::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse create(@Valid @RequestBody CreateLoanApplicationRequest request) {
        return loanApplicationMapper.toResponse(loanApplicationService.submitApplication(request));
    }

    @GetMapping("/{id}")
    public LoanApplicationResponse getById(@PathVariable Long id) {
        return loanApplicationMapper.toResponse(loanApplicationService.getApplication(id));
    }

    @GetMapping("/{id}/payment-schedule")
    public List<PaymentScheduleEntryResponse> getPaymentSchedule(@PathVariable Long id) {
        loanApplicationService.getApplication(id);
        return paymentScheduleService.getSchedule(id).stream()
                .map(paymentScheduleMapper::toResponse)
                .toList();
    }

    @PostMapping("/{id}/approve")
    public LoanApplicationResponse approve(@PathVariable Long id) {
        return loanApplicationMapper.toResponse(loanApplicationService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public LoanApplicationResponse reject(@PathVariable Long id, @Valid @RequestBody RejectLoanRequest request) {
        return loanApplicationMapper.toResponse(loanApplicationService.reject(id, request.getRejectionReason()));
    }

    @PostMapping("/{id}/regenerate-schedule")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void regenerateSchedule(@PathVariable Long id) {
        loanApplicationService.regenerateSchedule(id);
    }
}
