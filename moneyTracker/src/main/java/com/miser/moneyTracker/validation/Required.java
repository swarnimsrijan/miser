package com.miser.moneyTracker.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The field must be present and not null, so a missing value is a 400 rather
 * than a NullPointerException in the service.
 *
 * <p>Same check as {@code @NotNull}, but springdoc doesn't know it, so it
 * doesn't add the field to the schema's {@code required} list. The generated
 * web and Flutter request models therefore stay unchanged.
 */
@Documented
@Constraint(validatedBy = RequiredValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Required {

    String message() default "must not be null";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
