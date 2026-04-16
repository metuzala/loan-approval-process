package com.coopbank.practice.loanapproval.service;

import com.coopbank.practice.loanapproval.exception.NotFoundException;
import com.coopbank.practice.loanapproval.repository.SystemParameterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SystemParameterService {

    private final SystemParameterRepository systemParameterRepository;

    public BigDecimal getEuriborRate() {
        return new BigDecimal(getValue("EURIBOR_RATE"));
    }

    public int getMaxAge() {
        return Integer.parseInt(getValue("MAX_AGE_LIMIT"));
    }

    private String getValue(String key) {
        return systemParameterRepository.findById(key)
                .orElseThrow(() -> new NotFoundException(key))
                .getValue();
    }
}
