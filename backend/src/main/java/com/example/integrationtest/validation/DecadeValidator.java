package com.example.integrationtest.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.Year;
import java.util.regex.Pattern;

public class DecadeValidator implements ConstraintValidator<ValidDecade, String> {

    private static final Pattern DECADE_PATTERN = Pattern.compile("^(\\d{4})s$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true; // let @NotBlank handle null/blank
        var matcher = DECADE_PATTERN.matcher(value);
        if (!matcher.matches()) return false;
        int year = Integer.parseInt(matcher.group(1));
        int currentYear = Year.now().getValue();
        return year >= 1000 && year <= currentYear && year % 10 == 0;
    }
}
