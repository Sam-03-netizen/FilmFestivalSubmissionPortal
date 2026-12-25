package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class FilmmakerProfileService {
    private static final String EMAIL_CONSTRAINT = "uk_filmmaker_profiles_email";
    private final FilmmakerProfileRepository profileRepository;

    public FilmmakerProfileService(FilmmakerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        checkEmailAvailable(request.getEmail(), null);
        FilmmakerProfile profile = new FilmmakerProfile(
                request.getName(), request.getEmail(), request.getBio(), request.getTags());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse findAll(int page, int size) {
        return toPageResponse(profileRepository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = getProfile(id);
        checkEmailAvailable(request.getEmail(), id);
        profile.setName(request.getName());
        profile.setEmail(request.getEmail());
        profile.setBio(request.getBio());
        profile.setTags(request.getTags());
        return save(profile);
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = getProfile(id);
        if (request.isNameProvided()) {
            if (request.getName() == null) throw new InvalidRequestException("name cannot be null");
            profile.setName(request.getName());
        }
        if (request.isEmailProvided()) {
            if (request.getEmail() == null) throw new InvalidRequestException("email cannot be null");
            checkEmailAvailable(request.getEmail(), id);
            profile.setEmail(request.getEmail());
        }
        if (request.isBioProvided()) profile.setBio(request.getBio());
        if (request.isTagsProvided()) profile.setTags(request.getTags());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPageResponse(profileRepository.findDistinctByTag(tag, pageable(page, size)));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private FilmmakerProfilePageResponse toPageResponse(Page<FilmmakerProfile> result) {
        return new FilmmakerProfilePageResponse(result.map(this::toResponse).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(),
                result.getTotalElements() == 0 || result.isFirst(),
                result.getTotalElements() == 0 || result.isLast());
    }

    private FilmmakerProfile getProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private void checkEmailAvailable(String email, Long currentId) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        profileRepository.findByEmailIgnoreCase(normalized).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new DuplicateFilmmakerProfileEmailException(email);
            }
        });
    }

    private FilmmakerProfileResponse save(FilmmakerProfile profile) {
        try {
            return toResponse(profileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            if (isEmailConstraintViolation(exception)) {
                throw new DuplicateFilmmakerProfileEmailException(profile.getEmail());
            }
            throw exception;
        }
    }

    private boolean isEmailConstraintViolation(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation
                    && EMAIL_CONSTRAINT.equalsIgnoreCase(violation.getConstraintName())) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), List.copyOf(profile.getTags()));
    }

}
