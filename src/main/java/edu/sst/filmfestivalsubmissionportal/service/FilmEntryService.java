package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FilmEntryService {
    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository profileRepository;

    public FilmEntryService(FilmEntryRepository filmEntryRepository,
                            FilmmakerProfileRepository profileRepository) {
        this.filmEntryRepository = filmEntryRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = getOwner(request.getOwnerId());
        FilmEntry entry = new FilmEntry(request.getTitle(), request.getSynopsis(), request.getTags(), owner);
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return filmEntryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        return toResponse(getEntry(id));
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = getEntry(id);
        FilmmakerProfile owner = getOwner(request.getOwnerId());
        entry.setTitle(request.getTitle());
        entry.setSynopsis(request.getSynopsis());
        entry.setTags(request.getTags());
        entry.setOwner(owner);
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry entry = getEntry(id);
        if (request.isTitleProvided()) {
            if (request.getTitle() == null) throw badRequest("title cannot be null");
            entry.setTitle(request.getTitle());
        }
        if (request.isSynopsisProvided()) entry.setSynopsis(request.getSynopsis());
        if (request.isTagsProvided()) entry.setTags(request.getTags());
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) throw badRequest("ownerId cannot be null");
            entry.setOwner(getOwner(request.getOwnerId()));
        }
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        return filmEntryRepository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);
        return filmEntryRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private FilmEntry getEntry(Long id) {
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film entry not found"));
    }

    private FilmmakerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Filmmaker profile not found"));
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(entry.getId(), entry.getTitle(), entry.getSynopsis(),
                List.copyOf(entry.getTags()), entry.getOwner().getId());
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
