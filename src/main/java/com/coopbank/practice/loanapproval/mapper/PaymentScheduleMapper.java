package com.coopbank.practice.loanapproval.mapper;

import com.coopbank.practice.loanapproval.dto.PaymentScheduleEntryResponse;
import com.coopbank.practice.loanapproval.entity.PaymentScheduleEntry;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentScheduleMapper {
    PaymentScheduleEntryResponse toResponse(PaymentScheduleEntry entry);
}
