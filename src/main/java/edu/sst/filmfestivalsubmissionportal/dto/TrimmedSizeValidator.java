package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TrimmedSizeValidator implements ConstraintValidator<TrimmedSize, String> {
    private int minimum;
    private int maximum;

    @Override
    public void initialize(TrimmedSize constraint) {
        minimum = constraint.min();
        maximum = constraint.max();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        int trimmedLength = value.trim().length();
        return trimmedLength >= minimum && trimmedLength <= maximum;
    }
}
