package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public class FilmmakerProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String bio;
    private List<String> tags;

    public FilmmakerProfileResponse(Long id, String name, String email, String bio, List<String> tags) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.tags = tags;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getBio() { return bio; }
    public List<String> getTags() { return tags; }
}
