package com.coopbank.practice.loanapproval.repository;

import com.coopbank.practice.loanapproval.entity.SystemParameter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemParameterRepository extends JpaRepository<SystemParameter, String> {
}
