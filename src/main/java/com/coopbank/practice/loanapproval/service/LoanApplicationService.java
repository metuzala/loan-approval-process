package com.coopbank.practice.loanapproval.service;

import com.coopbank.practice.loanapproval.dto.CreateLoanApplicationRequest;
import com.coopbank.practice.loanapproval.entity.LoanApplication;
import com.coopbank.practice.loanapproval.enums.LoanStatus;
import com.coopbank.practice.loanapproval.enums.RejectionReason;
import com.coopbank.practice.loanapproval.exception.BusinessException;
import com.coopbank.practice.loanapproval.exception.NotFoundException;
import com.coopbank.practice.loanapproval.repository.LoanApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanApplicationService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final PersonalCodeService personalCodeService;
    private final PaymentScheduleService paymentScheduleService;
    private final SystemParameterService systemParameterService;

    public List<LoanApplication> getAllApplications() {
        return loanApplicationRepository.findAllByOrderByIdDesc();
    }

    public LoanApplication getApplication(Long id) {
        return loanApplicationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Loan application not found: " + id));
    }

    public LoanApplication approve(Long id) {
        LoanApplication application = getApplication(id);
        if (application.getStatus() != LoanStatus.IN_REVIEW) {
            throw new BusinessException("Cannot approve application with status: " + application.getStatus());
        }
        application.setStatus(LoanStatus.APPROVED);
        return loanApplicationRepository.save(application);
    }

    public LoanApplication reject(Long id, RejectionReason reason) {
        LoanApplication application = getApplication(id);
        if (application.getStatus() != LoanStatus.IN_REVIEW) {
            throw new BusinessException("Cannot reject application with status: " + application.getStatus());
        }
        application.setStatus(LoanStatus.REJECTED);
        application.setRejectionReason(reason);
        return loanApplicationRepository.save(application);
    }

    public void regenerateSchedule(Long id) {
        LoanApplication application = getApplication(id);
        if (application.getStatus() != LoanStatus.IN_REVIEW) {
            throw new BusinessException("Cannot regenerate schedule with status: " + application.getStatus());
        }
        paymentScheduleService.generateSchedule(application);
    }

    public LoanApplication submitApplication(CreateLoanApplicationRequest request) {
        if (loanApplicationRepository.existsByPersonalCodeAndStatusIn(
                request.getPersonalCode(),
                List.of(LoanStatus.IN_REVIEW))) {
            throw new BusinessException("Customer already has an active loan application");
        }

        LoanApplication application = new LoanApplication();
        application.setFirstName(request.getFirstName());
        application.setLastName(request.getLastName());
        application.setPersonalCode(request.getPersonalCode());
        application.setLoanPeriodMonths(request.getLoanPeriodMonths());
        application.setInterestMargin(request.getInterestMargin());
        application.setBaseInterestRate(
                request.getBaseInterestRate() != null
                        ? request.getBaseInterestRate()
                        : systemParameterService.getEuriborRate()
        );
        application.setLoanAmount(request.getLoanAmount());

        int age = PersonalCodeService.CalculateAge(request.getPersonalCode());

        if (age > systemParameterService.getMaxAge()) {
            application.setStatus(LoanStatus.REJECTED);
            application.setRejectionReason(RejectionReason.CUSTOMER_TOO_OLD);
            return loanApplicationRepository.save(application);
        }

        application.setStatus(LoanStatus.IN_REVIEW);
        LoanApplication savedApplication = loanApplicationRepository.save(application);

        paymentScheduleService.generateSchedule(savedApplication);

        return savedApplication;
    }
}
