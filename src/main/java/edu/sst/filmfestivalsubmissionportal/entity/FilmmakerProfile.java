package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "filmmaker_profiles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_filmmaker_profiles_email", columnNames = "email")
})
public class FilmmakerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(length = 2000)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "filmmaker_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false)
    private List<String> tags = new ArrayList<>();

    public FilmmakerProfile() {
    }

    public FilmmakerProfile(String name, String email, String bio, List<String> tags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        setTags(tags);
    }

    @PrePersist
    @PreUpdate
    private void normalizeEmail() {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags == null ? new ArrayList<>() : new ArrayList<>(tags);
    }
}
