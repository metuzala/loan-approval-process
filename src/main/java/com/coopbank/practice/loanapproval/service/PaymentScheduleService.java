package com.coopbank.practice.loanapproval.service;

import com.coopbank.practice.loanapproval.entity.LoanApplication;
import com.coopbank.practice.loanapproval.entity.PaymentScheduleEntry;
import com.coopbank.practice.loanapproval.repository.PaymentScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentScheduleService {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
    private static final int SCALE = 2;

    private final PaymentScheduleRepository paymentScheduleRepository;

    public List<PaymentScheduleEntry> getSchedule(Long loanApplicationId) {
        return paymentScheduleRepository.findByLoanApplicationIdOrderByInstallmentNumberAsc(loanApplicationId);
    }

    @Transactional
    public void generateSchedule(LoanApplication loanApplication) {
        paymentScheduleRepository.deleteByLoanApplicationId(loanApplication.getId());

        BigDecimal principal = loanApplication.getLoanAmount();
        int months = loanApplication.getLoanPeriodMonths();

        BigDecimal annualRatePercent = loanApplication.getBaseInterestRate()
                .add(loanApplication.getInterestMargin());

        BigDecimal monthlyRate = annualRatePercent
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        LocalDate firstPaymentDate = loanApplication.getFirstPaymentDate() != null
                ? loanApplication.getFirstPaymentDate()
                : LocalDate.now();

        List<PaymentScheduleEntry> entries = new ArrayList<>();

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            generateZeroInterestSchedule(loanApplication, principal, months, firstPaymentDate, entries);
        } else {
            generateAnnuitySchedule(loanApplication, principal, months, monthlyRate, firstPaymentDate, entries);
        }

        paymentScheduleRepository.saveAll(entries);
    }

    private void generateZeroInterestSchedule(
            LoanApplication loanApplication,
            BigDecimal principal,
            int months,
            LocalDate firstPaymentDate,
            List<PaymentScheduleEntry> entries
    ) {
        BigDecimal monthlyPayment = principal
                .divide(BigDecimal.valueOf(months), SCALE, RoundingMode.HALF_UP);

        BigDecimal remainingBalance = principal;

        for (int i = 1; i <= months; i++) {
            BigDecimal principalPart = (i == months)
                    ? remainingBalance
                    : monthlyPayment;

            BigDecimal interestPart = BigDecimal.ZERO;
            BigDecimal totalPayment = principalPart;

            remainingBalance = remainingBalance.subtract(principalPart)
                    .setScale(SCALE, RoundingMode.HALF_UP);

            PaymentScheduleEntry entry = new PaymentScheduleEntry();
            entry.setLoanApplication(loanApplication);
            entry.setInstallmentNumber(i);
            entry.setPaymentDate(firstPaymentDate.plusMonths(i - 1));
            entry.setMonthlyPayment(totalPayment.setScale(SCALE, RoundingMode.HALF_UP));
            entry.setPrincipalPart(principalPart.setScale(SCALE, RoundingMode.HALF_UP));
            entry.setInterestPart(interestPart.setScale(SCALE, RoundingMode.HALF_UP));
            entry.setRemainingBalance(remainingBalance.max(BigDecimal.ZERO).setScale(SCALE, RoundingMode.HALF_UP));

            entries.add(entry);
        }
    }

    private void generateAnnuitySchedule(
            LoanApplication loanApplication,
            BigDecimal principal,
            int months,
            BigDecimal monthlyRate,
            LocalDate firstPaymentDate,
            List<PaymentScheduleEntry> entries
    ) {
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate, MC);
        BigDecimal power = onePlusR.pow(months, MC);

        BigDecimal monthlyPayment = principal
                .multiply(monthlyRate, MC)
                .multiply(power, MC)
                .divide(power.subtract(BigDecimal.ONE, MC), SCALE, RoundingMode.HALF_UP);

        BigDecimal remainingBalance = principal;

        for (int i = 1; i <= months; i++) {
            BigDecimal interestPart = remainingBalance
                    .multiply(monthlyRate, MC)
                    .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal principalPart = monthlyPayment.subtract(interestPart)
                    .setScale(SCALE, RoundingMode.HALF_UP);

            if (i == months) {
                principalPart = remainingBalance.setScale(SCALE, RoundingMode.HALF_UP);
                monthlyPayment = principalPart.add(interestPart).setScale(SCALE, RoundingMode.HALF_UP);
            }

            remainingBalance = remainingBalance.subtract(principalPart)
                    .setScale(SCALE, RoundingMode.HALF_UP);

            if (remainingBalance.compareTo(BigDecimal.ZERO) < 0) {
                remainingBalance = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
            }

            PaymentScheduleEntry entry = new PaymentScheduleEntry();
            entry.setLoanApplication(loanApplication);
            entry.setInstallmentNumber(i);
            entry.setPaymentDate(firstPaymentDate.plusMonths(i - 1));
            entry.setMonthlyPayment(monthlyPayment);
            entry.setPrincipalPart(principalPart);
            entry.setInterestPart(interestPart);
            entry.setRemainingBalance(remainingBalance);

            entries.add(entry);
        }
    }
}