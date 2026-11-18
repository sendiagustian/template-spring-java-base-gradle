package com.sendistudio.base.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.sendistudio.base.IntegrationTestBase;
import com.sendistudio.base.app.helpers.SeederHelper;

class SeederIntegrationTest extends IntegrationTestBase {

    private static final String DEMO_USER = "demo-user";

    @Autowired
    private SeederHelper seeder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanTable() {
        jdbcTemplate.update("DELETE FROM notes");
    }

    @Test
    void seedingTwiceDoesNotDuplicateRows() {
        seeder.seed();
        seeder.seed();

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM notes WHERE owner_id = ?", Integer.class,
                DEMO_USER)).isEqualTo(2);
    }

    @Test
    void seededRowsAreReadableThroughTheApi() throws Exception {
        seeder.seed();

        mockMvc.perform(get("/api/v1/notes").param("status", "published").header("Authorization", bearer(DEMO_USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("Welcome"))
                .andExpect(jsonPath("$.data[0].created_at").value(endsWith("+07:00")));
    }
}
