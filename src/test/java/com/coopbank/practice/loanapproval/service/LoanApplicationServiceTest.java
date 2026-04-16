package com.coopbank.practice.loanapproval.service;

import com.coopbank.practice.loanapproval.dto.CreateLoanApplicationRequest;
import com.coopbank.practice.loanapproval.entity.LoanApplication;
import com.coopbank.practice.loanapproval.enums.LoanStatus;
import com.coopbank.practice.loanapproval.enums.RejectionReason;
import com.coopbank.practice.loanapproval.exception.BusinessException;
import com.coopbank.practice.loanapproval.repository.LoanApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LoanApplicationServiceTest {

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @Mock
    @SuppressWarnings("unused")
    private PersonalCodeService personalCodeService;

    @Mock
    private PaymentScheduleService paymentScheduleService;

    @Mock
    private SystemParameterService systemParameterService;

    @InjectMocks
    private LoanApplicationService loanApplicationService;

    @BeforeEach
    void setUp() {
        when(systemParameterService.getMaxAge()).thenReturn(70);
    }

    private CreateLoanApplicationRequest validRequest() {
        CreateLoanApplicationRequest req = new CreateLoanApplicationRequest();
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setPersonalCode("39001011234");
        req.setLoanPeriodMonths(12);
        req.setInterestMargin(new BigDecimal("1.0"));
        req.setBaseInterestRate(new BigDecimal("3.5"));
        req.setLoanAmount(new BigDecimal("10000"));
        return req;
    }

    @Test
    void eligibleApplicant_setsInReview() {
        try (MockedStatic<PersonalCodeService> mocked = Mockito.mockStatic(PersonalCodeService.class)) {
            mocked.when(() -> PersonalCodeService.CalculateAge(anyString())).thenReturn(30);
            when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(false);
            when(loanApplicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            assertThat(loanApplicationService.submitApplication(validRequest()).getStatus())
                    .isEqualTo(LoanStatus.IN_REVIEW);
        }
    }

    @Test
    void eligibleApplicant_generatesSchedule() {
        try (MockedStatic<PersonalCodeService> mocked = Mockito.mockStatic(PersonalCodeService.class)) {
            mocked.when(() -> PersonalCodeService.CalculateAge(anyString())).thenReturn(30);
            when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(false);
            when(loanApplicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            loanApplicationService.submitApplication(validRequest());

            verify(paymentScheduleService).generateSchedule(any(LoanApplication.class));
        }
    }

    @Test
    void age70_notRejected() {
        try (MockedStatic<PersonalCodeService> mocked = Mockito.mockStatic(PersonalCodeService.class)) {
            mocked.when(() -> PersonalCodeService.CalculateAge(anyString())).thenReturn(70);
            when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(false);
            when(loanApplicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            assertThat(loanApplicationService.submitApplication(validRequest()).getStatus())
                    .isEqualTo(LoanStatus.IN_REVIEW);
        }
    }

    @Test
    void age71_rejectedAsTooOld() {
        try (MockedStatic<PersonalCodeService> mocked = Mockito.mockStatic(PersonalCodeService.class)) {
            mocked.when(() -> PersonalCodeService.CalculateAge(anyString())).thenReturn(71);
            when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(false);
            when(loanApplicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            LoanApplication result = loanApplicationService.submitApplication(validRequest());

            assertThat(result.getStatus()).isEqualTo(LoanStatus.REJECTED);
            assertThat(result.getRejectionReason()).isEqualTo(RejectionReason.CUSTOMER_TOO_OLD);
        }
    }

    @Test
    void tooOld_scheduleNotGenerated() {
        try (MockedStatic<PersonalCodeService> mocked = Mockito.mockStatic(PersonalCodeService.class)) {
            mocked.when(() -> PersonalCodeService.CalculateAge(anyString())).thenReturn(71);
            when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(false);
            when(loanApplicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            loanApplicationService.submitApplication(validRequest());

            verify(paymentScheduleService, never()).generateSchedule(any());
        }
    }

    @Test
    void configurableMaxAge_rejectsAtCustomLimit() {
        when(systemParameterService.getMaxAge()).thenReturn(60);
        try (MockedStatic<PersonalCodeService> mocked = Mockito.mockStatic(PersonalCodeService.class)) {
            mocked.when(() -> PersonalCodeService.CalculateAge(anyString())).thenReturn(61);
            when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(false);
            when(loanApplicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            LoanApplication result = loanApplicationService.submitApplication(validRequest());

            assertThat(result.getStatus()).isEqualTo(LoanStatus.REJECTED);
            assertThat(result.getRejectionReason()).isEqualTo(RejectionReason.CUSTOMER_TOO_OLD);
        }
    }

    @Test
    void duplicateApplication_throwsBusinessException() {
        when(loanApplicationRepository.existsByPersonalCodeAndStatusIn(anyString(), anyList())).thenReturn(true);

        assertThatThrownBy(() -> loanApplicationService.submitApplication(validRequest()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("active loan application");
    }
}
