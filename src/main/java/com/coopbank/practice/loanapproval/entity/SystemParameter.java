package com.coopbank.practice.loanapproval.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "system_parameter")
@Getter
@NoArgsConstructor
public class SystemParameter {

    @Id
    @Column(name = "param_key", length = 50)
    private String key;

    @Column(name = "param_value", nullable = false, length = 255)
    private String value;
}
