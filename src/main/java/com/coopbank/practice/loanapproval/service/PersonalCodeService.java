package com.coopbank.practice.loanapproval.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

@Service
public class PersonalCodeService {
    public static LocalDate extractBirtDate(String personalCode) {
        if (personalCode == null || personalCode.length() != 11) {
            throw new IllegalArgumentException("Personal code must be at least 11 digits!");
        }
        int centuryMarker = Character.getNumericValue(personalCode.charAt(0));
        int year = Integer.parseInt(personalCode.substring(1,3));
        int month = Integer.parseInt(personalCode.substring(3, 5));
        int day = Integer.parseInt(personalCode.substring(5, 7));

        int century;
        switch (centuryMarker) {
            case 1,2 -> century = 1800;
            case 3,4 -> century = 1900;
            case 5,6 -> century = 2000;
            default -> throw new IllegalArgumentException("Invalid personal code century marker");
        }

        return LocalDate.of(century + year, month, day);

    }

    public static int CalculateAge(String personalCode) {
        LocalDate birthDate = extractBirtDate(personalCode);
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}
