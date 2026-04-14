package com.coopbank.practice.loanapproval.mapper;


import com.coopbank.practice.loanapproval.dto.LoanApplicationResponse;
import com.coopbank.practice.loanapproval.entity.LoanApplication;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoanApplicationMapper {

   LoanApplicationResponse toResponse(LoanApplication loanApplication);
}