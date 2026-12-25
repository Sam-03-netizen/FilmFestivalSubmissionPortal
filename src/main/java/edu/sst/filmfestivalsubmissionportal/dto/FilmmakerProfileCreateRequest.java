package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class FilmmakerProfileCreateRequest {
    @NotBlank
    @TrimmedSize(min = 2, max = 100)
    private String name;
    @NotBlank
    @Email
    @TrimmedSize(max = 254)
    private String email;
    @NotBlank
    @TrimmedSize(min = 5, max = 1000)
    private String bio;
    @NotNull
    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim(); }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
