package com.coopbank.practice.loanapproval.controller;

import com.coopbank.practice.loanapproval.ContainerConfig;
import com.coopbank.practice.loanapproval.dto.CreateLoanApplicationRequest;
import com.coopbank.practice.loanapproval.dto.LoanApplicationResponse;
import com.coopbank.practice.loanapproval.enums.LoanStatus;
import com.coopbank.practice.loanapproval.enums.RejectionReason;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ImportTestcontainers(ContainerConfig.class)
class LoanApplicationControllerTest {

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultStatusHandler(status -> true, (req, res) -> {})
                .build();
    }

    private CreateLoanApplicationRequest validRequest(String personalCode) {
        CreateLoanApplicationRequest req = new CreateLoanApplicationRequest();
        req.setFirstName("MARY ÄNN");
        req.setLastName("O'CONNEŽ-ŠUSLIK");
        req.setPersonalCode(personalCode);
        req.setLoanPeriodMonths(24);
        req.setInterestMargin(new BigDecimal("1.0"));
        req.setBaseInterestRate(new BigDecimal("3.5"));
        req.setLoanAmount(new BigDecimal("10000"));
        return req;
    }

    @Test
    void submit_validRequest_returnsReview() {
        ResponseEntity<LoanApplicationResponse> response = restClient.post()
                .uri("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(validRequest("39001011234"))
                .retrieve()
                .toEntity(LoanApplicationResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isPositive();
        assertThat(response.getBody().getStatus()).isEqualTo(LoanStatus.IN_REVIEW);
        assertThat(response.getBody().getRejectionReason()).isNull();
    }

    @Test
    void submit_customerTooOld_returnsRejected() {
        ResponseEntity<LoanApplicationResponse> response = restClient.post()
                .uri("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(validRequest("34501011234"))
                .retrieve()
                .toEntity(LoanApplicationResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(LoanStatus.REJECTED);
        assertThat(response.getBody().getRejectionReason()).isEqualTo(RejectionReason.CUSTOMER_TOO_OLD);
    }

    @Test
    void submit_missingFields_returns400() {
        ResponseEntity<Void> response = restClient.post()
                .uri("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateLoanApplicationRequest())
                .retrieve()
                .toBodilessEntity();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void submit_loanAmountBelowMinimum_returns400() {
        CreateLoanApplicationRequest req = validRequest("39005051234");
        req.setLoanAmount(new BigDecimal("999"));

        ResponseEntity<Void> response = restClient.post()
                .uri("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .retrieve()
                .toBodilessEntity();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void submit_duplicateActiveApplication_returns400() {
        String personalCode = "39003031234";
        restClient.post()
                .uri("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(validRequest(personalCode))
                .retrieve()
                .toBodilessEntity();

        ResponseEntity<Void> response = restClient.post()
                .uri("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(validRequest(personalCode))
                .retrieve()
                .toBodilessEntity();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
