package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public FilmEntryPageResponse findAll(int page, int size) {
        return toPageResponse(filmEntryRepository.findAll(pageable(page, size)));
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
            if (request.getTitle() == null) throw new InvalidRequestException("title cannot be null");
            entry.setTitle(request.getTitle());
        }
        if (request.isSynopsisProvided()) entry.setSynopsis(request.getSynopsis());
        if (request.isTagsProvided()) entry.setTags(request.getTags());
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) throw new InvalidRequestException("ownerId cannot be null");
            entry.setOwner(getOwner(request.getOwnerId()));
        }
        return toResponse(filmEntryRepository.saveAndFlush(entry));
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse searchByTag(String tag, int page, int size) {
        return toPageResponse(filmEntryRepository.findDistinctByTag(tag, pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwner(ownerId);
        return toPageResponse(filmEntryRepository.findByOwner_Id(ownerId, pageable(page, size)));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private FilmEntryPageResponse toPageResponse(Page<FilmEntry> result) {
        return new FilmEntryPageResponse(result.map(this::toResponse).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(),
                result.getTotalElements() == 0 || result.isFirst(),
                result.getTotalElements() == 0 || result.isLast());
    }

    private FilmEntry getEntry(Long id) {
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new FilmEntryNotFoundException(id));
    }

    private FilmmakerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(ownerId));
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(entry.getId(), entry.getTitle(), entry.getSynopsis(),
                List.copyOf(entry.getTags()), entry.getOwner().getId());
    }

}
