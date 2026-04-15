package com.coopbank.practice.loanapproval;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

@SpringBootTest
@ImportTestcontainers(ContainerConfig.class)
class LoanApprovalProcessApplicationTests {

	@Test
	void contextLoads() {
	}

}
