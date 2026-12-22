package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class FilmmakerProfileService {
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
    public List<FilmmakerProfileResponse> findAll() {
        return profileRepository.findAll().stream().map(this::toResponse).toList();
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
            if (request.getName() == null) throw badRequest("name cannot be null");
            profile.setName(request.getName());
        }
        if (request.isEmailProvided()) {
            if (request.getEmail() == null) throw badRequest("email cannot be null");
            checkEmailAvailable(request.getEmail(), id);
            profile.setEmail(request.getEmail());
        }
        if (request.isBioProvided()) profile.setBio(request.getBio());
        if (request.isTagsProvided()) profile.setTags(request.getTags());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        return profileRepository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    private FilmmakerProfile getProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Filmmaker profile not found"));
    }

    private void checkEmailAvailable(String email, Long currentId) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        profileRepository.findByEmailIgnoreCase(normalized).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
            }
        });
    }

    private FilmmakerProfileResponse save(FilmmakerProfile profile) {
        try {
            return toResponse(profileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use", exception);
        }
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), List.copyOf(profile.getTags()));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
