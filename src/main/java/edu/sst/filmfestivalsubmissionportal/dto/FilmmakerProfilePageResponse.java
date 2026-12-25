package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public record FilmmakerProfilePageResponse(List<FilmmakerProfileResponse> content, int page, int size,
        long totalElements, int totalPages, boolean first, boolean last) { }
