package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class FilmmakerProfilePatchRequest {
    private String name;
    private String email;
    private String bio;
    private List<@NotBlank String> tags;
    private boolean nameProvided;
    private boolean emailProvided;
    private boolean bioProvided;
    private boolean tagsProvided;

    @JsonSetter("name")
    public void setName(String name) { this.nameProvided = true; this.name = name; }
    @Pattern(regexp = ".*\\S.*")
    public String getName() { return name; }
    @JsonSetter("email")
    public void setEmail(String email) { this.emailProvided = true; this.email = email; }
    @Email
    public String getEmail() { return email; }
    @JsonSetter("bio")
    public void setBio(String bio) { this.bioProvided = true; this.bio = bio; }
    @Size(max = 2000)
    public String getBio() { return bio; }
    @JsonSetter("tags")
    public void setTags(List<String> tags) { this.tagsProvided = true; this.tags = tags; }
    public List<String> getTags() { return tags; }

    @JsonIgnore public boolean isNameProvided() { return nameProvided; }
    @JsonIgnore public boolean isEmailProvided() { return emailProvided; }
    @JsonIgnore public boolean isBioProvided() { return bioProvided; }
    @JsonIgnore public boolean isTagsProvided() { return tagsProvided; }
}
