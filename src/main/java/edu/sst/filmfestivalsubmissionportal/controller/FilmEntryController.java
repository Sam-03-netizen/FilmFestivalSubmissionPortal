package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
@Validated
public class FilmEntryController {
    private final FilmEntryService filmEntryService;

    public FilmEntryController(FilmEntryService filmEntryService) {
        this.filmEntryService = filmEntryService;
    }

    @PostMapping
    public ResponseEntity<FilmEntryResponse> create(@Valid @RequestBody FilmEntryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(filmEntryService.create(request));
    }

    @GetMapping
    public List<FilmEntryResponse> findAll() {
        return filmEntryService.findAll();
    }

    @GetMapping("/{id}")
    public FilmEntryResponse findById(@PathVariable Long id) {
        return filmEntryService.findById(id);
    }

    @PutMapping("/{id}")
    public FilmEntryResponse replace(@PathVariable Long id,
            @Valid @RequestBody FilmEntryReplaceRequest request) {
        return filmEntryService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmEntryResponse patch(@PathVariable Long id,
            @Valid @RequestBody FilmEntryPatchRequest request) {
        return filmEntryService.patch(id, request);
    }

    @GetMapping("/search")
    public List<FilmEntryResponse> searchByTag(@RequestParam @NotBlank String tag) {
        return filmEntryService.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<FilmEntryResponse> findByOwnerId(@PathVariable @Positive Long ownerId) {
        return filmEntryService.findByOwnerId(ownerId);
    }
}
