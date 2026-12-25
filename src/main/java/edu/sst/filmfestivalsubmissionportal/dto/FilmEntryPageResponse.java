package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public record FilmEntryPageResponse(List<FilmEntryResponse> content, int page, int size,
        long totalElements, int totalPages, boolean first, boolean last) { }
