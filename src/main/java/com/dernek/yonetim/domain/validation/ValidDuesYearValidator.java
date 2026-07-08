package com.dernek.yonetim.domain.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

/**
 * Yıl değerinin 1900 ile günümüz yılı (dahil) arasında olduğunu kontrol eder.
 */
public class ValidDuesYearValidator implements ConstraintValidator<ValidDuesYear, Integer> {

    private static final int MIN_YEAR = 1900;

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // @NotNull ile ayrıca kontrol edilir
        }
        int currentYear = Year.now().getValue();
        return value >= MIN_YEAR && value <= currentYear;
    }
}
