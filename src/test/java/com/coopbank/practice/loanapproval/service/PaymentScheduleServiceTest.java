package com.coopbank.practice.loanapproval.service;

import com.coopbank.practice.loanapproval.entity.LoanApplication;
import com.coopbank.practice.loanapproval.entity.PaymentScheduleEntry;
import com.coopbank.practice.loanapproval.repository.PaymentScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentScheduleServiceTest {

    @Mock
    private PaymentScheduleRepository paymentScheduleRepository;

    @InjectMocks
    private PaymentScheduleService paymentScheduleService;

    @Captor
    private ArgumentCaptor<List<PaymentScheduleEntry>> entriesCaptor;

    private LoanApplication buildApp(BigDecimal loanAmount, int months, BigDecimal baseRate, BigDecimal margin) {
        LoanApplication app = new LoanApplication();
        app.setId(1L);
        app.setLoanAmount(loanAmount);
        app.setLoanPeriodMonths(months);
        app.setBaseInterestRate(baseRate);
        app.setInterestMargin(margin);
        app.setFirstPaymentDate(LocalDate.of(2024, 1, 1));
        return app;
    }

    @Test
    void annuity_entryCountMatchesMonths() {
        paymentScheduleService.generateSchedule(buildApp(new BigDecimal("10000"), 12, new BigDecimal("5"), new BigDecimal("1")));

        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
        assertThat(entriesCaptor.getValue()).hasSize(12);
    }

    @Test
    void annuity_lastBalanceIsZero() {
        paymentScheduleService.generateSchedule(buildApp(new BigDecimal("10000"), 12, new BigDecimal("5"), new BigDecimal("1")));

        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
        assertThat(entriesCaptor.getValue().getLast().getRemainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void annuity_paymentDatesIncrementMonthly() {
        LocalDate firstDate = LocalDate.of(2024, 1, 1);
        LoanApplication app = buildApp(new BigDecimal("10000"), 3, new BigDecimal("5"), new BigDecimal("1"));
        app.setFirstPaymentDate(firstDate);

        paymentScheduleService.generateSchedule(app);

        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
        List<PaymentScheduleEntry> entries = entriesCaptor.getValue();
        assertThat(entries.get(0).getPaymentDate()).isEqualTo(firstDate);
        assertThat(entries.get(1).getPaymentDate()).isEqualTo(firstDate.plusMonths(1));
        assertThat(entries.get(2).getPaymentDate()).isEqualTo(firstDate.plusMonths(2));
    }

    @Test
    void annuity_interestDecreasesOverTime() {
        paymentScheduleService.generateSchedule(buildApp(new BigDecimal("20000"), 24, new BigDecimal("6"), new BigDecimal("1")));

        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
        List<PaymentScheduleEntry> entries = entriesCaptor.getValue();
        assertThat(entries.getFirst().getInterestPart()).isGreaterThan(entries.getLast().getInterestPart());
    }

    @Test
    void zeroInterest_interestPartsAreZero() {
        paymentScheduleService.generateSchedule(buildApp(new BigDecimal("12000"), 12, BigDecimal.ZERO, BigDecimal.ZERO));

        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
        entriesCaptor.getValue().forEach(e -> assertThat(e.getInterestPart()).isEqualByComparingTo(BigDecimal.ZERO));
    }

    @Test
    void zeroInterest_principalSumsToLoanAmount() {
        BigDecimal loanAmount = new BigDecimal("12000");
        paymentScheduleService.generateSchedule(buildApp(loanAmount, 12, BigDecimal.ZERO, BigDecimal.ZERO));

        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
        BigDecimal total = entriesCaptor.getValue().stream()
                .map(PaymentScheduleEntry::getPrincipalPart)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(total).isEqualByComparingTo(loanAmount);
    }

    @Test
    void deletesExistingEntriesBeforeSaving() {
        LoanApplication app = buildApp(new BigDecimal("10000"), 6, new BigDecimal("5"), new BigDecimal("1"));

        paymentScheduleService.generateSchedule(app);

        verify(paymentScheduleRepository).deleteByLoanApplicationId(app.getId());
        verify(paymentScheduleRepository).saveAll(entriesCaptor.capture());
    }
}
