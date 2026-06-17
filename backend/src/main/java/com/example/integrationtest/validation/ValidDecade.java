package com.example.integrationtest.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DecadeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDecade {
    String message() default "decade must be in format YYYYs (e.g. 1970s), year between 1000 and current year, and a multiple of 10";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
