package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class FilmEntryPatchRequest {
    private String title;
    private String synopsis;
    private List<@NotBlank String> tags;
    private Long ownerId;
    private boolean titleProvided;
    private boolean synopsisProvided;
    private boolean tagsProvided;
    private boolean ownerIdProvided;

    @JsonSetter("title")
    public void setTitle(String title) { this.titleProvided = true; this.title = title; }
    @Pattern(regexp = ".*\\S.*")
    public String getTitle() { return title; }
    @JsonSetter("synopsis")
    public void setSynopsis(String synopsis) { this.synopsisProvided = true; this.synopsis = synopsis; }
    @Size(max = 4000)
    public String getSynopsis() { return synopsis; }
    @JsonSetter("tags")
    public void setTags(List<String> tags) { this.tagsProvided = true; this.tags = tags; }
    public List<String> getTags() { return tags; }
    @JsonSetter("ownerId")
    public void setOwnerId(Long ownerId) { this.ownerIdProvided = true; this.ownerId = ownerId; }
    @Positive
    public Long getOwnerId() { return ownerId; }

    @JsonIgnore public boolean isTitleProvided() { return titleProvided; }
    @JsonIgnore public boolean isSynopsisProvided() { return synopsisProvided; }
    @JsonIgnore public boolean isTagsProvided() { return tagsProvided; }
    @JsonIgnore public boolean isOwnerIdProvided() { return ownerIdProvided; }
}
