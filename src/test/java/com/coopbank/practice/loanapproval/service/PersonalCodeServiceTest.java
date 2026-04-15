package com.coopbank.practice.loanapproval.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Period;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersonalCodeServiceTest {

    @Test
    void extractBirthDate_1900s() {
        assertThat(PersonalCodeService.extractBirtDate("39001011234")).isEqualTo(LocalDate.of(1990, 1, 1));
    }

    @Test
    void extractBirthDate_2000s() {
        assertThat(PersonalCodeService.extractBirtDate("50201151234")).isEqualTo(LocalDate.of(2002, 1, 15));
    }

    @Test
    void extractBirthDate_1800s() {
        assertThat(PersonalCodeService.extractBirtDate("19001011234")).isEqualTo(LocalDate.of(1890, 1, 1));
    }

    @Test
    void extractBirthDate_nullThrows() {
        assertThatThrownBy(() -> PersonalCodeService.extractBirtDate(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void extractBirthDate_wrongLengthThrows() {
        assertThatThrownBy(() -> PersonalCodeService.extractBirtDate("390010112"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void extractBirthDate_invalidCenturyMarkerThrows() {
        assertThatThrownBy(() -> PersonalCodeService.extractBirtDate("79001011234"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void calculateAge_matchesBirthDateExtraction() {
        String code = "39001011234";
        int expected = Period.between(PersonalCodeService.extractBirtDate(code), LocalDate.now()).getYears();
        assertThat(PersonalCodeService.CalculateAge(code)).isEqualTo(expected);
    }

    @Test
    void calculateAge_oldPersonIsOver70() {
        assertThat(PersonalCodeService.CalculateAge("33001011234")).isGreaterThan(70);
    }

    @Test
    void calculateAge_youngPersonIsUnder70() {
        assertThat(PersonalCodeService.CalculateAge("50001011234")).isLessThan(70);
    }
}
