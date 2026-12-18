
package com.codewithcp12.auctionmanager.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.slf4j.MDC;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class FlywayMigrationTests {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("auction_manager_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    // Database and Flyway tests

    @Test
    void shouldCreateApplicationSchema() {
        Boolean schemaExists = jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM information_schema.schemata
                    WHERE schema_name = 'auction_manager'
                )
                """,
                Boolean.class
        );

        assertThat(schemaExists).isTrue();
    }

    @Test
    void shouldCreateCompetitionsTable() {
        Boolean tableExists = jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM information_schema.tables
                    WHERE table_schema = 'auction_manager'
                    AND table_name = 'competitions'
                )
                """,
                Boolean.class
        );

        assertThat(tableExists).isTrue();
    }

    @Test
    void shouldRecordFlywayMigrations() {
        Integer migrationCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM public.flyway_schema_history
                WHERE version IS NOT NULL
                  AND success = true
                """,
                Integer.class
        );

        assertThat(migrationCount).isEqualTo(2);
    }

    @Test
    void shouldGenerateUuidWhenCompetitionIsCreated() {
        UUID generatedId = jdbcTemplate.queryForObject(
                """
                INSERT INTO auction_manager.competitions (name)
                VALUES ('Test Competition')
                RETURNING id
                """,
                UUID.class
        );

        assertThat(generatedId).isNotNull();
    }

    @Test
    void shouldRejectInvalidCompetitionDates() {
        assertThatThrownBy(() ->
                jdbcTemplate.update(
                        """
                        INSERT INTO auction_manager.competitions
                            (name, start_date, end_date)
                        VALUES (?, ?, ?)
                        """,
                        "Invalid Competition",
                        LocalDate.of(2027, 5, 10),
                        LocalDate.of(2027, 5, 1)
                )
        ).hasMessageContaining("chk_competitions_dates");
    }

    // Actuator health endpoint tests

    @Test
    void shouldReturnHealthyApplicationStatus() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldReturnHealthyLivenessStatus() throws Exception {
        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldReturnHealthyReadinessStatus() throws Exception {
        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldGenerateCorrelationIdWhenRequestDoesNotContainOne()
            throws Exception {

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Correlation-ID"))
                .andExpect(header().string(
                        "X-Correlation-ID",
                        org.hamcrest.Matchers.matchesPattern(
                                "^[0-9a-fA-F-]{36}$"
                        )
                ));
    }

    @Test
    void shouldPreserveValidIncomingCorrelationId()
            throws Exception {

        String correlationId = "123e4567-e89b-12d3-a456-426614174000";

        mockMvc.perform(
                        get("/actuator/health")
                                .header("X-Correlation-ID", correlationId)
                )
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "X-Correlation-ID",
                        correlationId
                ));
    }

    @Test
    void shouldGenerateNewCorrelationIdWhenIncomingIdIsInvalid()
            throws Exception {

        String invalidId = "invalid-correlation-id";

        mockMvc.perform(
                        get("/actuator/health")
                                .header("X-Correlation-ID", invalidId)
                )
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Correlation-ID"))
                .andExpect(header().string(
                        "X-Correlation-ID",
                        org.hamcrest.Matchers.not(invalidId)
                ));
    }

    @Test
    void shouldClearCorrelationIdAfterRequestCompletes() throws Exception {

        mockMvc.perform(get("/actuator/health")
                        .header(
                                "X-Correlation-ID",
                                "123e4567-e89b-12d3-a456-426614174000"
                        ))
                .andExpect(status().isOk());

        assertThat(MDC.get("correlationId")).isNull();
    }
}
