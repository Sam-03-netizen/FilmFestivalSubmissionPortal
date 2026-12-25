package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PatchRequestValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPatchRequest {
    String message() default "PATCH request contains an invalid field";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
