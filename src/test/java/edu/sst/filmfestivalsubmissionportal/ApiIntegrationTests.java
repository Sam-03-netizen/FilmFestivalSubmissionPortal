package edu.sst.filmfestivalsubmissionportal;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTests {
    private static final String PROFILE_JSON = """
            {"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}
            """;
    private static final String FILM_JSON = """
            {"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":%d}
            """;

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private FilmmakerProfileRepository profileRepository;
    @Autowired private FilmEntryRepository filmEntryRepository;

    @BeforeEach
    void clearDatabase() {
        filmEntryRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void emptyListsReturnEmptyArrays() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void profileEndpointsCreateListGetReplacePatchAndSearch() throws Exception {
        long id = createProfile("Mira Sen", "mira@example.test", "Independent documentary filmmaker", "documentary");

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mockMvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("mira@example.test"));

        String replacement = """
                {"name":"Mira S.","email":"MIRA@example.test","bio":"Updated bio","tags":["documentary","short-film"]}
                """;
        mockMvc.perform(put("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content(replacement))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Mira S."));

        mockMvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mira Sen\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Mira Sen"))
                .andExpect(jsonPath("$.bio").value("Updated bio"));
        mockMvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.bio").doesNotExist());
        mockMvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags").isEmpty());
        mockMvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":[\"documentary\",\"DOCUMENTARY\"]}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/profiles/search").param("tag", "DoCuMeNtArY"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/profiles/search").param("tag", "doc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void filmEndpointsCreateListGetReplacePatchSearchAndFindByOwner() throws Exception {
        long ownerId = createProfile("Mira Sen", "mira@example.test", "Independent documentary filmmaker", "documentary");
        long otherOwnerId = createProfile("Other Filmmaker", "other@example.test", "Bio", "drama");
        long filmId = createFilm(ownerId, "Night Market", "Short documentary about an evening market", "short-film");

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(filmId));
        mockMvc.perform(get("/api/listings/{id}", filmId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ownerId").value(ownerId));

        String replacement = """
                {"title":"Night Market Updated","synopsis":"Replacement synopsis","tags":["short-film"],"ownerId":%d}
                """.formatted(otherOwnerId);
        mockMvc.perform(put("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON).content(replacement))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(filmId))
                .andExpect(jsonPath("$.ownerId").value(otherOwnerId));

        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Night Market\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Night Market"))
                .andExpect(jsonPath("$.synopsis").value("Replacement synopsis"));
        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"synopsis\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.synopsis").doesNotExist());
        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags").isEmpty());
        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":[\"short-film\",\"SHORT-FILM\"]}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/listings/search").param("tag", "SHORT-FILM"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(filmId))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/listings/search").param("tag", "short"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/listings/by-owner/{id}", otherOwnerId))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(filmId));

        long ownerWithoutFilms = createProfile("No Films", "none@example.test", "Bio", "drama");
        mockMvc.perform(get("/api/listings/by-owner/{id}", ownerWithoutFilms))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/listings/by-owner/{id}", 99999L)).andExpect(status().isNotFound());
    }

    @Test
    void validationMissingRecordsOwnersAndDuplicateEmailReturnExpectedStatuses() throws Exception {
        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"tags\":[]}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Night Market\",\"ownerId\":0," +
                                "\"tags\":[\" \"],\"synopsis\":\"sample\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/{id}", 99999L)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/profiles/{id}", 99999L).contentType(MediaType.APPLICATION_JSON)
                        .content(PROFILE_JSON))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/{id}", 99999L)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/listings/{id}", 99999L).contentType(MediaType.APPLICATION_JSON)
                        .content(FILM_JSON.formatted(1L)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                        .content(FILM_JSON.formatted(99999L)))
                .andExpect(status().isNotFound());

        long profileId = createProfile("Mira Sen", "mira@example.test", "Independent documentary filmmaker", "documentary");
        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Another Mira\",\"email\":\"MIRA@example.test\",\"bio\":\"Bio\",\"tags\":[]}"))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                        .content(PROFILE_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(profileId));

        long filmId = createFilm(profileId, "Night Market", "Short documentary about an evening market", "short-film");
        mockMvc.perform(put("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content(FILM_JSON.formatted(99999L)))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerId\":99999}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/listings/{id}", filmId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerId\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());
    }

    private long createProfile(String name, String email, String bio, String tag) throws Exception {
        String json = """
                {"name":"%s","email":"%s","bio":"%s","tags":["%s"]}
                """.formatted(name, email, bio, tag);
        MvcResult result = mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertNotNull(response.get("id"));
        return response.get("id").asLong();
    }

    private long createFilm(long ownerId, String title, String synopsis, String tag) throws Exception {
        String json = """
                {"title":"%s","synopsis":"%s","tags":["%s"],"ownerId":%d}
                """.formatted(title, synopsis, tag, ownerId);
        MvcResult result = mockMvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertNotNull(response.get("id"));
        return response.get("id").asLong();
    }
}
