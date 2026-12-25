package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EntityRepositoryTests {

    @Autowired
    private FilmmakerProfileRepository profileRepository;

    @Autowired
    private FilmEntryRepository filmEntryRepository;

    @Test
    void savesFilmmakerAndFilmWithOwner() {
        FilmmakerProfile profile = saveMira();
        FilmEntry film = filmEntryRepository.saveAndFlush(new FilmEntry(
                "Night Market",
                "Short documentary about an evening market",
                List.of("short-film"),
                profile));

        assertTrue(profile.getId() != null);
        assertTrue(film.getId() != null);
        assertEquals(profile.getId(), film.getOwner().getId());
        assertEquals("Independent documentary filmmaker", profile.getBio());
    }

    @Test
    void findsProfileByEmailRegardlessOfCase() {
        saveMira();

        assertEquals("mira@example.test", profileRepository
                .findByEmailIgnoreCase("MIRA@EXAMPLE.TEST").orElseThrow().getEmail());
    }

    @Test
    void searchesCompleteTagsWithoutCaseSensitivityAndReturnsDistinctProfiles() {
        FilmmakerProfile profile = new FilmmakerProfile(
                "Mira Sen", "mira@example.test", "Independent documentary filmmaker",
                List.of("documentary", "DOCUMENTARY"));
        profileRepository.saveAndFlush(profile);

        List<FilmmakerProfile> matches = profileRepository
                .findDistinctByTag("DoCuMeNtArY", PageRequest.of(0, 10)).getContent();

        assertEquals(1, matches.size());
        assertEquals(profile.getId(), matches.get(0).getId());
        assertTrue(profileRepository.findDistinctByTag("doc", PageRequest.of(0, 10)).getContent().isEmpty());
        assertTrue(profileRepository.findDistinctByTag("no-match", PageRequest.of(0, 10)).getContent().isEmpty());
    }

    @Test
    void searchesFilmsByCompleteTagAndReturnsDistinctEntries() {
        FilmmakerProfile profile = saveMira();
        FilmEntry film = filmEntryRepository.saveAndFlush(new FilmEntry(
                "Night Market", "Short documentary about an evening market",
                List.of("short-film", "SHORT-FILM"), profile));

        List<FilmEntry> matches = filmEntryRepository
                .findDistinctByTag("SHORT-FILM", PageRequest.of(0, 10)).getContent();

        assertEquals(1, matches.size());
        assertEquals(film.getId(), matches.get(0).getId());
        assertTrue(filmEntryRepository.findDistinctByTag("short", PageRequest.of(0, 10)).getContent().isEmpty());
        assertTrue(filmEntryRepository.findDistinctByTag("no-match", PageRequest.of(0, 10)).getContent().isEmpty());
    }

    @Test
    void findsFilmsByOwnerId() {
        FilmmakerProfile profile = saveMira();
        filmEntryRepository.saveAndFlush(new FilmEntry(
                "Night Market", "Short documentary about an evening market",
                List.of("short-film"), profile));

        List<FilmEntry> ownedFilms = filmEntryRepository
                .findByOwner_Id(profile.getId(), PageRequest.of(0, 10)).getContent();

        assertEquals(1, ownedFilms.size());
        assertEquals("Night Market", ownedFilms.get(0).getTitle());
        assertTrue(filmEntryRepository.findByOwner_Id(-1L, PageRequest.of(0, 10)).getContent().isEmpty());
    }

    @Test
    void databaseRejectsDuplicateEmailsEvenWhenCaseDiffers() {
        profileRepository.saveAndFlush(new FilmmakerProfile(
                "Mira Sen", "mira@example.test", "Bio", List.of("documentary")));
        assertThrows(DataIntegrityViolationException.class, () -> profileRepository.saveAndFlush(
                new FilmmakerProfile("Another Mira", "MIRA@EXAMPLE.TEST", "Bio", List.of())));
    }

    @Test
    void databaseRequiresFilmOwner() {
        assertThrows(DataIntegrityViolationException.class, () -> filmEntryRepository.saveAndFlush(
                new FilmEntry("Night Market", "Short documentary about an evening market",
                        List.of("short-film"), null)));
    }

    private FilmmakerProfile saveMira() {
        return profileRepository.saveAndFlush(new FilmmakerProfile(
                "Mira Sen",
                "mira@example.test",
                "Independent documentary filmmaker",
                List.of("documentary")));
    }
}

