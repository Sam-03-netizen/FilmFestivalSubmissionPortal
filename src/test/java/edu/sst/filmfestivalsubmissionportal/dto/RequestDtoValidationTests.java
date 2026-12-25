package edu.sst.filmfestivalsubmissionportal.dto;

import tools.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestDtoValidationTests {
    private static Validator validator;
    private static ObjectMapper mapper;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
        mapper = new ObjectMapper();
    }

    @Test
    void profileCreateAndReplaceEnforceAllProfileRules() {
        FilmmakerProfileCreateRequest create = validProfileCreate();
        assertTrue(validator.validate(create).isEmpty());
        create.setName(" ");
        create.setEmail("bad-email");
        create.setBio("tiny");
        create.setTags(List.of(" "));
        assertFalse(validator.validate(create).isEmpty());

        FilmmakerProfileReplaceRequest replace = new FilmmakerProfileReplaceRequest();
        replace.setName("A");
        replace.setEmail("bad-email");
        replace.setBio("tiny");
        replace.setTags(List.of("x".repeat(41)));
        assertFalse(validator.validate(replace).isEmpty());
    }

    @Test
    void profileCreateRejectsMissingNullLengthAndTagCountViolations() {
        assertFalse(validator.validate(new FilmmakerProfileCreateRequest()).isEmpty());
        FilmmakerProfileCreateRequest request = validProfileCreate();
        request.setName(null);
        request.setEmail(null);
        request.setBio(null);
        request.setTags(null);
        assertFalse(validator.validate(request).isEmpty());
        request = validProfileCreate();
        request.setName("x".repeat(101));
        request.setBio("x".repeat(1001));
        request.setEmail("x".repeat(245) + "@example.test");
        request.setTags(java.util.Collections.nCopies(11, "tag"));
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void profileReplaceRejectsMissingAndNullRequiredFields() {
        assertFalse(validator.validate(new FilmmakerProfileReplaceRequest()).isEmpty());
        FilmmakerProfileReplaceRequest request = new FilmmakerProfileReplaceRequest();
        request.setName(null); request.setEmail(null); request.setBio(null); request.setTags(null);
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void filmCreateAndReplaceEnforceAllFilmRules() {
        FilmEntryCreateRequest create = validFilmCreate();
        assertTrue(validator.validate(create).isEmpty());
        create.setOwnerId(0L);
        create.setTags(List.of("x".repeat(41)));
        assertFalse(validator.validate(create).isEmpty());

        FilmEntryReplaceRequest replace = new FilmEntryReplaceRequest();
        replace.setTitle("A");
        replace.setSynopsis("tiny");
        replace.setTags(List.of("ok"));
        replace.setOwnerId(null);
        assertFalse(validator.validate(replace).isEmpty());
    }

    @Test
    void filmCreateAndReplaceRejectMissingNullAndTooLongValues() {
        assertFalse(validator.validate(new FilmEntryCreateRequest()).isEmpty());
        FilmEntryCreateRequest create = validFilmCreate();
        create.setTitle(null); create.setSynopsis(null); create.setTags(null); create.setOwnerId(null);
        assertFalse(validator.validate(create).isEmpty());

        FilmEntryReplaceRequest replace = new FilmEntryReplaceRequest();
        assertFalse(validator.validate(replace).isEmpty());
        replace.setTitle("T".repeat(101)); replace.setSynopsis("S".repeat(1001));
        replace.setTags(java.util.Collections.nCopies(11, "tag")); replace.setOwnerId(-1L);
        assertFalse(validator.validate(replace).isEmpty());
    }

    @Test
    void patchEmptyObjectsAreValidAndSuppliedValuesAreValidated() throws Exception {
        FilmmakerProfilePatchRequest emptyProfile = mapper.readValue("{}", FilmmakerProfilePatchRequest.class);
        assertTrue(validator.validate(emptyProfile, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest nullName = mapper.readValue("{\"name\":null}", FilmmakerProfilePatchRequest.class);
        assertFalse(validator.validate(nullName, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest tags = mapper.readValue("{\"tags\":[]}", FilmmakerProfilePatchRequest.class);
        assertTrue(validator.validate(tags, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest badTag = mapper.readValue("{\"tags\":[\" \"]}", FilmmakerProfilePatchRequest.class);
        assertFalse(validator.validate(badTag, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest validName = mapper.readValue("{\"name\":\"Jo\"}", FilmmakerProfilePatchRequest.class);
        assertTrue(validator.validate(validName, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest nullTags = mapper.readValue("{\"tags\":null}", FilmmakerProfilePatchRequest.class);
        assertFalse(validator.validate(nullTags, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest clearBio = mapper.readValue("{\"bio\":null}", FilmmakerProfilePatchRequest.class);
        assertTrue(validator.validate(clearBio, PatchField.class).isEmpty());

        FilmEntryPatchRequest emptyFilm = mapper.readValue("{}", FilmEntryPatchRequest.class);
        assertTrue(validator.validate(emptyFilm, PatchField.class).isEmpty());
        FilmEntryPatchRequest nullOwner = mapper.readValue("{\"ownerId\":null}", FilmEntryPatchRequest.class);
        assertFalse(validator.validate(nullOwner, PatchField.class).isEmpty());
        FilmEntryPatchRequest clearTags = mapper.readValue("{\"tags\":[]}", FilmEntryPatchRequest.class);
        assertTrue(validator.validate(clearTags, PatchField.class).isEmpty());
        FilmEntryPatchRequest nullFilmTags = mapper.readValue("{\"tags\":null}", FilmEntryPatchRequest.class);
        assertFalse(validator.validate(nullFilmTags, PatchField.class).isEmpty());
        FilmEntryPatchRequest nullTitle = mapper.readValue("{\"title\":null}", FilmEntryPatchRequest.class);
        assertFalse(validator.validate(nullTitle, PatchField.class).isEmpty());
        FilmEntryPatchRequest invalidTitle = mapper.readValue("{\"title\":\"x\"}", FilmEntryPatchRequest.class);
        assertFalse(validator.validate(invalidTitle, PatchField.class).isEmpty());
        FilmEntryPatchRequest nullSynopsis = mapper.readValue("{\"synopsis\":null}", FilmEntryPatchRequest.class);
        assertTrue(validator.validate(nullSynopsis, PatchField.class).isEmpty());
    }

    @Test
    void stringLengthsAreMeasuredAfterTrimming() throws Exception {
        FilmmakerProfileCreateRequest profile = validProfileCreate();
        profile.setName(" x ");
        assertFalse(validator.validate(profile).isEmpty(), "trimmed one-character name must fail");
        profile.setName("  Mira Sen  ");
        profile.setBio("  A biography  ");
        profile.setTags(List.of("  doc  "));
        String maximumEmail = "a".repeat(64) + "@" + "b".repeat(63) + "."
                + "c".repeat(63) + "." + "d".repeat(61);
        assertEquals(254, maximumEmail.length());
        profile.setEmail("          " + maximumEmail + "          ");
        assertEquals(maximumEmail.length(), profile.getEmail().length());
        assertTrue(validator.validate(profile).isEmpty());

        FilmEntryCreateRequest film = validFilmCreate();
        film.setTitle(" x ");
        assertFalse(validator.validate(film).isEmpty(), "trimmed one-character title must fail");
        film.setTitle("  Film Title  ");
        film.setSynopsis("  abc  ");
        film.setTags(List.of(" " + "x".repeat(41) + " "));
        assertFalse(validator.validate(film).isEmpty(), "41-character trimmed tag must fail");
        film.setSynopsis("  A valid synopsis  ");
        film.setTags(List.of("  doc  "));
        assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    void patchPresenceAndTrimmedLengthsRemainCorrect() throws Exception {
        FilmmakerProfilePatchRequest omittedProfile = mapper.readValue("{}", FilmmakerProfilePatchRequest.class);
        assertFalse(omittedProfile.isNameProvided());
        assertFalse(omittedProfile.isEmailProvided());
        assertTrue(validator.validate(omittedProfile, PatchField.class).isEmpty());

        FilmmakerProfilePatchRequest shortName = mapper.readValue("{\"name\":\" x \"}", FilmmakerProfilePatchRequest.class);
        assertTrue(shortName.isNameProvided());
        assertFalse(validator.validate(shortName, PatchField.class).isEmpty());
        FilmmakerProfilePatchRequest validEmail = mapper.readValue(
                "{\"email\":\"          a@example.test          \"}", FilmmakerProfilePatchRequest.class);
        assertEquals("a@example.test", validEmail.getEmail());
        assertTrue(validator.validate(validEmail, PatchField.class).isEmpty());

        FilmEntryPatchRequest omittedFilm = mapper.readValue("{}", FilmEntryPatchRequest.class);
        assertFalse(omittedFilm.isTitleProvided());
        assertTrue(validator.validate(omittedFilm, PatchField.class).isEmpty());
        FilmEntryPatchRequest nullTitle = mapper.readValue("{\"title\":null}", FilmEntryPatchRequest.class);
        assertTrue(nullTitle.isTitleProvided());
        assertFalse(validator.validate(nullTitle, PatchField.class).isEmpty());
        FilmEntryPatchRequest emptyTags = mapper.readValue("{\"tags\":[]}", FilmEntryPatchRequest.class);
        assertTrue(emptyTags.isTagsProvided());
        assertTrue(validator.validate(emptyTags, PatchField.class).isEmpty());
    }

    @Test
    void patchRequiredNullViolationsUseRequestPropertyPaths() throws Exception {
        assertPatchPath(mapper.readValue("{\"name\":null}", FilmmakerProfilePatchRequest.class), "name");
        assertPatchPath(mapper.readValue("{\"email\":null}", FilmmakerProfilePatchRequest.class), "email");
        assertPatchPath(mapper.readValue("{\"tags\":null}", FilmmakerProfilePatchRequest.class), "tags");
        assertPatchPath(mapper.readValue("{\"title\":null}", FilmEntryPatchRequest.class), "title");
        assertPatchPath(mapper.readValue("{\"ownerId\":null}", FilmEntryPatchRequest.class), "ownerId");
        assertPatchPath(mapper.readValue("{\"tags\":null}", FilmEntryPatchRequest.class), "tags");
    }

    @Test
    void whitespaceOnlyPatchValuesHaveOneViolationPerProperty() throws Exception {
        FilmmakerProfilePatchRequest profileName = mapper.readValue(
                "{\"name\":\"   \"}", FilmmakerProfilePatchRequest.class);
        assertSinglePatchPath(profileName, "name");
        FilmEntryPatchRequest filmTitle = mapper.readValue(
                "{\"title\":\"   \"}", FilmEntryPatchRequest.class);
        assertSinglePatchPath(filmTitle, "title");
        FilmmakerProfilePatchRequest profileTag = mapper.readValue(
                "{\"tags\":[\"   \"]}", FilmmakerProfilePatchRequest.class);
        assertSinglePatchPath(profileTag, "tags[0].<list element>");
        FilmEntryPatchRequest filmTag = mapper.readValue(
                "{\"tags\":[\"   \"]}", FilmEntryPatchRequest.class);
        assertSinglePatchPath(filmTag, "tags[0].<list element>");
    }

    private void assertPatchPath(Object request, String expectedPath) {
        Set<ConstraintViolation<Object>> violations = validator.validate(request, PatchField.class);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(expectedPath)),
                "expected violation path " + expectedPath + " in " + violations);
    }

    private void assertSinglePatchPath(Object request, String expectedPath) {
        Set<ConstraintViolation<Object>> violations = validator.validate(request, PatchField.class);
        assertEquals(1, violations.size());
        assertEquals(expectedPath, violations.iterator().next().getPropertyPath().toString());
    }

    private FilmmakerProfileCreateRequest validProfileCreate() {
        FilmmakerProfileCreateRequest request = new FilmmakerProfileCreateRequest();
        request.setName("A Name");
        request.setEmail("a@example.test");
        request.setBio("Valid biography");
        request.setTags(List.of());
        return request;
    }

    private FilmEntryCreateRequest validFilmCreate() {
        FilmEntryCreateRequest request = new FilmEntryCreateRequest();
        request.setTitle("A Title");
        request.setSynopsis("Valid synopsis");
        request.setTags(List.of());
        request.setOwnerId(1L);
        return request;
    }
}
