package io.github.vmetlxor.mindshelf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.vmetlxor.mindshelf.ai.api.EmbeddingModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "mindshelf.embedding.model.id=test-model",
        "mindshelf.embedding.model.dimensions=3"
})
class MindshelfApplicationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class DatabaseConfiguration {

        @Bean
        @ServiceConnection
        PostgreSQLContainer<?> postgres() {
            DockerImageName image = DockerImageName.parse("pgvector/pgvector:1.0.0-pg17-bookworm")
                    .asCompatibleSubstituteFor("postgres");
            return new PostgreSQLContainer<>(image);
        }
    }

    @Test
    void bindsEmbeddingModelWithoutInference(@Autowired EmbeddingModel model) {
        assertEquals(new EmbeddingModel("test-model", 3), model);
    }

    @Test
    void migrationEnablesPgvectorOnFreshDatabase(@Autowired JdbcClient jdbc) {
        String extension = jdbc.sql("SELECT extname FROM pg_extension WHERE extname = 'vector'")
                .query(String.class).single();
        assertEquals("vector", extension);
        int dimensions = jdbc.sql("SELECT vector_dims('[1,2,3]'::vector)").query(Integer.class).single();
        assertEquals(3, dimensions);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/actuator/health/liveness", "/actuator/health/readiness"})
    void reportsHealthy(String endpoint, @Autowired TestRestTemplate client) {
        ResponseEntity<JsonNode> response = client.getForEntity(endpoint, JsonNode.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        JsonNode body = response.getBody();
        assertNotNull(body);
        assertEquals("UP", body.path("status").asText());
    }
}
