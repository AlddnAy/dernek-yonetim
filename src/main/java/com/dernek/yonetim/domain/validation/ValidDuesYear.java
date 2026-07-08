package com.dernek.yonetim.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Aidat yılı: 1900 ile günümüz yılı (dahil) arasında olmalı.
 * Her yıl otomatik güncellenir (2026'da max 2026, 2027'de max 2027).
 */
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidDuesYearValidator.class)
@Documented
public @interface ValidDuesYear {

    String message() default "Aidat yılı 1900 ile günümüz yılı arasında olmalıdır";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
