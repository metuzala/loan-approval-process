package com.coopbank.practice.loanapproval.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class SystemParameterResponse {
    private BigDecimal euriborRate;
    private Integer maxAgeLimit;
}
