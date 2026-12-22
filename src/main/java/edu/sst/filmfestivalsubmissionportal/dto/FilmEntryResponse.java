package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public class FilmEntryResponse {
    private Long id;
    private String title;
    private String synopsis;
    private List<String> tags;
    private Long ownerId;

    public FilmEntryResponse(Long id, String title, String synopsis, List<String> tags, Long ownerId) {
        this.id = id;
        this.title = title;
        this.synopsis = synopsis;
        this.tags = tags;
        this.ownerId = ownerId;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getSynopsis() { return synopsis; }
    public List<String> getTags() { return tags; }
    public Long getOwnerId() { return ownerId; }
}
