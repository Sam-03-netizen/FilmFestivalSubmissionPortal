package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class FilmEntryReplaceRequest {
    @NotBlank @TrimmedSize(min = 2, max = 100)
    private String title;
    @NotBlank @TrimmedSize(min = 5, max = 1000)
    private String synopsis;
    @NotNull @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags;
    @NotNull
    @Positive
    private Long ownerId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}
