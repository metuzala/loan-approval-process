package com.coopbank.practice.loanapproval.controller;

import com.coopbank.practice.loanapproval.dto.SystemParameterResponse;
import com.coopbank.practice.loanapproval.service.SystemParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system-parameters")
@RequiredArgsConstructor
public class SystemParameterController {

    private final SystemParameterService systemParameterService;

    @GetMapping
    public SystemParameterResponse get() {
        return new SystemParameterResponse(
                systemParameterService.getEuriborRate(),
                systemParameterService.getMaxAge()
        );
    }
}
