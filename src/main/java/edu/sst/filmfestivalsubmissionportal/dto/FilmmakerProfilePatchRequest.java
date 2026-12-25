package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.List;

@ValidPatchRequest(groups = PatchField.class)
public class FilmmakerProfilePatchRequest {
    private String name;
    private String email;
    private String bio;
    @Size(max = 10, groups = PatchField.class)
    private List<@TrimmedSize(min = 1, max = 40, groups = PatchField.class) String> tags;
    private boolean nameProvided;
    private boolean emailProvided;
    private boolean bioProvided;
    private boolean tagsProvided;

    @JsonSetter("name")
    public void setName(String name) { this.nameProvided = true; this.name = name; }
    @TrimmedSize(min = 2, max = 100, groups = PatchField.class)
    public String getName() { return name; }
    @JsonSetter("email")
    public void setEmail(String email) { this.emailProvided = true; this.email = email == null ? null : email.trim(); }
    @Email(groups = PatchField.class)
    @TrimmedSize(min = 1, max = 254, groups = PatchField.class)
    public String getEmail() { return email; }
    @JsonSetter("bio")
    public void setBio(String bio) { this.bioProvided = true; this.bio = bio; }
    @TrimmedSize(min = 5, max = 1000, groups = PatchField.class)
    public String getBio() { return bio; }
    @JsonSetter("tags")
    public void setTags(List<String> tags) { this.tagsProvided = true; this.tags = tags; }
    public List<String> getTags() { return tags; }

    @JsonIgnore public boolean isNameProvided() { return nameProvided; }
    @JsonIgnore public boolean isEmailProvided() { return emailProvided; }
    @JsonIgnore public boolean isBioProvided() { return bioProvided; }
    @JsonIgnore public boolean isTagsProvided() { return tagsProvided; }
}
