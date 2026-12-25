package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PatchRequestValidator implements ConstraintValidator<ValidPatchRequest, Object> {
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        if (value instanceof FilmmakerProfilePatchRequest profile) {
            boolean valid = true;
            valid &= requireValue(context, "name", profile.isNameProvided(), profile.getName(), false);
            valid &= requireValue(context, "email", profile.isEmailProvided(), profile.getEmail(), false);
            valid &= requireValue(context, "bio", profile.isBioProvided(), profile.getBio(), true);
            valid &= requirePresent(context, "tags", profile.isTagsProvided(), profile.getTags());
            return valid;
        }
        if (value instanceof FilmEntryPatchRequest film) {
            boolean valid = true;
            valid &= requireValue(context, "title", film.isTitleProvided(), film.getTitle(), false);
            valid &= requireValue(context, "synopsis", film.isSynopsisProvided(), film.getSynopsis(), true);
            valid &= requirePresent(context, "tags", film.isTagsProvided(), film.getTags());
            valid &= requirePresent(context, "ownerId", film.isOwnerIdProvided(), film.getOwnerId());
            return valid;
        }
        return true;
    }

    private boolean requireValue(ConstraintValidatorContext context, String field,
            boolean provided, String value, boolean nullable) {
        if (!provided || nullable && value == null || value != null) {
            return true;
        }
        violation(context, field, "must not be null or blank");
        return false;
    }

    private boolean requirePresent(ConstraintValidatorContext context, String field,
            boolean provided, Object value) {
        if (!provided || value != null) {
            return true;
        }
        violation(context, field, "must not be null");
        return false;
    }

    private void violation(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
