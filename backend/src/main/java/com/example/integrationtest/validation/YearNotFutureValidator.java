package com.example.integrationtest.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.Year;

public class YearNotFutureValidator implements ConstraintValidator<ValidYearNotFuture, Integer> {
    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) return true; // let @NotNull handle null
        int currentYear = Year.now().getValue();
        return value >= 1000 && value <= currentYear;
    }
}
