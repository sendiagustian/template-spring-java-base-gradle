package com.sendistudio.base.domain.note;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;
import com.sendistudio.base.IntegrationTestBase;
import com.sendistudio.base.domain.note.repositories.NoteRepository;

import jakarta.servlet.http.Cookie;

class NoteIntegrationTest extends IntegrationTestBase {

    private static final String OWNER = "user-a";
    private static final String OTHER = "user-b";

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanTable() {
        noteRepository.deleteAll();
    }

    @Test
    void ownerCanCreateReadUpdateAndDelete() throws Exception {
        long id = create(OWNER, "{\"title\":\"First\",\"content\":\"Hello\"}");

        mockMvc.perform(get("/api/v1/notes/{id}", id).header("Authorization", bearer(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("First"))
                // stored as UTC, presented in application.timezone
                .andExpect(jsonPath("$.data.created_at").value(endsWith("+07:00")))
                .andExpect(jsonPath("$.data.updated_at").exists());

        mockMvc.perform(put("/api/v1/notes/{id}", id).with(csrfToken())
                .header("Authorization", bearer(OWNER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Renamed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Renamed"))
                // full replace: content was left out, so it is cleared
                .andExpect(jsonPath("$.data.content").doesNotExist());

        mockMvc.perform(delete("/api/v1/notes/{id}", id).with(csrfToken()).header("Authorization", bearer(OWNER)))
                .andExpect(status().isOk());
        assertThat(noteRepository.count()).isZero();
    }

    @Test
    void anotherUserCannotReachTheNote() throws Exception {
        long id = create(OWNER, "{\"title\":\"Private\"}");

        mockMvc.perform(get("/api/v1/notes/{id}", id).header("Authorization", bearer(OTHER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("not_found"));
        mockMvc.perform(put("/api/v1/notes/{id}", id).with(csrfToken())
                .header("Authorization", bearer(OTHER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Hijacked\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/notes/{id}", id).with(csrfToken()).header("Authorization", bearer(OTHER)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/notes").header("Authorization", bearer(OTHER)))
                .andExpect(jsonPath("$.data", hasSize(0)));

        assertThat(noteRepository.findById(id)).get().extracting("title").isEqualTo("Private");
    }

    @Test
    void undeclaredFieldIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/notes").with(csrfToken())
                .header("Authorization", bearer(OWNER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"x\",\"owner_id\":\"" + OTHER + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("malformed_body"));
        assertThat(noteRepository.count()).isZero();
    }

    @Test
    void invalidBodyAnswersFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/notes").with(csrfToken())
                .header("Authorization", bearer(OWNER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"  \"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("validation_failed"))
                .andExpect(jsonPath("$.errors.title").isArray());
    }

    @Test
    void writeWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/notes")
                .header("Authorization", bearer(OWNER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"x\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("csrf_invalid"));
    }

    @Test
    void csrfTokenFromTheEndpointIsAccepted() throws Exception {
        MvcResult tokenResult = mockMvc.perform(get("/api/csrf-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.header_name").value("X-XSRF-TOKEN"))
                .andReturn();
        String token = JsonPath.read(tokenResult.getResponse().getContentAsString(), "$.data.token");
        Cookie cookie = tokenResult.getResponse().getCookie("XSRF-TOKEN");
        assertThat(cookie).isNotNull();

        mockMvc.perform(post("/api/v1/notes")
                .cookie(cookie)
                .header("X-XSRF-TOKEN", token)
                .header("Authorization", bearer(OWNER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"With real token\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void missingTokenIsUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/notes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("unauthenticated"));
    }

    @Test
    void writesAreRateLimited() throws Exception {
        for (int i = 0; i < 30; i++) {
            create(OWNER, "{\"title\":\"Note " + i + "\"}");
        }
        mockMvc.perform(post("/api/v1/notes").with(csrfToken())
                .header("Authorization", bearer(OWNER))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"One too many\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.code").value("too_many_requests"));

        // the counter is per caller
        create(OTHER, "{\"title\":\"Someone else\"}");
    }

    @Test
    void listRunsAFixedNumberOfQueries() throws Exception {
        for (int i = 0; i < 5; i++) {
            create(OWNER, "{\"title\":\"Note " + i + "\"}");
        }

        long statements = countStatements(() -> mockMvc.perform(get("/api/v1/notes")
                .param("per_page", "3")
                .param("sort_by", "title")
                .header("Authorization", bearer(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.meta.total").value(5))
                .andExpect(jsonPath("$.meta.total_pages").value(2)));

        // one select for the page plus one count, whatever the page size (no N+1)
        assertThat(statements).isLessThanOrEqualTo(2);
    }

    @Test
    void statusIsStoredAndReturnedAsItsValue() throws Exception {
        long id = create(OWNER, "{\"title\":\"Ready\",\"status\":\"published\"}");

        mockMvc.perform(get("/api/v1/notes/{id}", id).header("Authorization", bearer(OWNER)))
                .andExpect(jsonPath("$.data.status").value("published"));
        // the column holds the enum value, never the ordinal or the constant name
        assertThat(jdbcTemplate.queryForObject("SELECT status FROM notes WHERE id = ?", String.class, id))
                .isEqualTo("published");
    }

    @Test
    void statusDefaultsToDraft() throws Exception {
        long id = create(OWNER, "{\"title\":\"No status\"}");

        mockMvc.perform(get("/api/v1/notes/{id}", id).header("Authorization", bearer(OWNER)))
                .andExpect(jsonPath("$.data.status").value("draft"));
    }

    @Test
    void unknownStatusInBodyIsRejected() throws Exception {
        for (String status : new String[] { "deleted", "PUBLISHED", "1" }) {
            mockMvc.perform(post("/api/v1/notes").with(csrfToken())
                    .header("Authorization", bearer(OWNER))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"x\",\"status\":\"" + status + "\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("malformed_body"));
        }
        assertThat(noteRepository.count()).isZero();
    }

    @Test
    void databaseRejectsAStatusOutsideTheCheckConstraint() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO notes (owner_id, title, status, created_at, updated_at) "
                        + "VALUES ('user-a', 'x', 'deleted', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)"))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("ck_notes_status");
    }

    @Test
    void listFiltersByStatusValue() throws Exception {
        create(OWNER, "{\"title\":\"Draft one\"}");
        create(OWNER, "{\"title\":\"Published one\",\"status\":\"published\"}");

        mockMvc.perform(get("/api/v1/notes").param("status", "published").header("Authorization", bearer(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("Published one"));
        mockMvc.perform(get("/api/v1/notes").param("status", "deleted").header("Authorization", bearer(OWNER)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errors.status[0]").value("has an invalid value"));
    }

    @Test
    void invalidSortDirectionIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/notes").param("sort_direction", "sideways").header("Authorization", bearer(OWNER)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/notes").param("sort_direction", "DESC").header("Authorization", bearer(OWNER)))
                .andExpect(status().isOk());
    }

    @Test
    void optionsComeFromTheEnum() throws Exception {
        mockMvc.perform(get("/api/v1/notes/options").header("Authorization", bearer(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.statuses[*].value").value(contains("draft", "published", "archived")))
                .andExpect(jsonPath("$.data.statuses[1].label").value("Published"));
    }

    private long create(String userId, String body) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/notes").with(csrfToken())
                .header("Authorization", bearer(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.data.id")).longValue();
    }
}
