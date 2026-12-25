package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.PatchField;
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

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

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
    public FilmEntryPageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return filmEntryService.findAll(page, size);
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
            @Validated(PatchField.class) @RequestBody FilmEntryPatchRequest request) {
        return filmEntryService.patch(id, request);
    }

    @GetMapping("/search")
    public FilmEntryPageResponse searchByTag(@RequestParam @NotBlank String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return filmEntryService.searchByTag(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public FilmEntryPageResponse findByOwnerId(@PathVariable @Positive Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return filmEntryService.findByOwnerId(ownerId, page, size);
    }
}
