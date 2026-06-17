package com.example.integrationtest.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = YearNotFutureValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidYearNotFuture {
    String message() default "year must be between 1000 and the current year";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
