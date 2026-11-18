package com.sendistudio.base.app;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import com.sendistudio.base.IntegrationTestBase;

class OpenApiGroupsTest extends IntegrationTestBase {

    @Test
    void scalarListsOneSourcePerGroup() throws Exception {
        mockMvc.perform(get("/api/docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/v3/api-docs/v1")))
                .andExpect(content().string(containsString("/v3/api-docs/system")));
    }

    @Test
    void v1DocumentHoldsApiPathsWithAuthorizationAndCsrf() throws Exception {
        mockMvc.perform(get("/v3/api-docs/v1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/notes']").exists())
                .andExpect(jsonPath("$.paths['/api/service-check']").doesNotExist())
                .andExpect(jsonPath("$.security[0].Authorization").exists())
                .andExpect(jsonPath("$.paths['/api/v1/notes'].post.security[0].Authorization").exists())
                .andExpect(jsonPath("$.paths['/api/v1/notes'].post.security[0].CSRF").exists())
                .andExpect(jsonPath("$.paths['/api/v1/notes'].get.security[0].CSRF").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/v1/notes'].post.responses['201']").exists());
    }

    @Test
    void systemDocumentIsOpenAndOnlyDeclaresItsTags() throws Exception {
        mockMvc.perform(get("/v3/api-docs/system"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/csrf-token']").exists())
                .andExpect(jsonPath("$.paths['/api/database-check']").exists())
                .andExpect(jsonPath("$.security").doesNotExist())
                .andExpect(jsonPath("$.tags[*].name").value(not(hasItem("Notes"))));
    }

    @Test
    void enumSchemasListTheJsonValues() throws Exception {
        mockMvc.perform(get("/v3/api-docs/v1"))
                .andExpect(jsonPath("$.components.schemas.NoteResponse.properties.status.enum")
                        .value(contains("draft", "published", "archived")))
                .andExpect(jsonPath("$.components.schemas.NoteRequest.properties.status.enum")
                        .value(contains("draft", "published", "archived")))
                .andExpect(jsonPath("$.paths['/api/v1/notes'].get.parameters[?(@.name == 'status')].schema.enum[*]")
                        .value(contains("draft", "published", "archived")))
                .andExpect(jsonPath("$.paths['/api/v1/notes'].get.parameters[?(@.name == 'sort_direction')].schema.enum[*]")
                        .value(contains("asc", "desc")));
    }

    @Test
    void schemasAndQueryParamsAreSnakeCase() throws Exception {
        mockMvc.perform(get("/v3/api-docs/v1"))
                .andExpect(jsonPath("$.components.schemas.NoteResponse.properties.created_at").exists())
                .andExpect(jsonPath("$.paths['/api/v1/notes'].get.parameters[*].name").value(hasItem("per_page")))
                .andExpect(jsonPath("$.paths['/api/v1/notes'].get.parameters[*].name").value(hasItem("sort_by")))
                .andExpect(jsonPath("$.paths['/api/v1/notes'].get.parameters[*].name").value(hasItem("search")));
    }
}
