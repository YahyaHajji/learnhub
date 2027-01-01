package ma.upf.learnhub.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import ma.upf.learnhub.domain.Level;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "DB_PASSWORD=test")
@AutoConfigureMockMvc
@Testcontainers
class CategoryIntegrationTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String unique(String prefix) { return prefix + "-" + UUID.randomUUID(); }
    private long category(String name) throws Exception {
        String body = mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("name", name))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value(name))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asLong();
    }
    private void course(long categoryId) throws Exception {
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("title", unique("Course"), "description", "Test",
                                "level", Level.BEGINNER, "categoryId", categoryId, "prerequisiteIds", new long[]{}))))
                .andExpect(status().isCreated());
    }

    @Test void createReadUpdateDeleteCategory() throws Exception {
        long id = category(unique("Category"));
        mvc.perform(get("/api/categories/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        String updated = unique("Updated");
        mvc.perform(put("/api/categories/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("name", updated))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value(updated));
        mvc.perform(delete("/api/categories/{id}", id)).andExpect(status().isNoContent());
    }

    @Test void duplicateCategoryIsConflictAndInvalidRequestIsBadRequest() throws Exception {
        String name = unique("Category"); category(name);
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("name", name.toUpperCase()))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
    }

    @Test void categoryWithCoursesCannotBeDeleted() throws Exception {
        long id = category(unique("Category")); course(id);
        mvc.perform(delete("/api/categories/{id}", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test void missingCategoryIsNotFound() throws Exception {
        mvc.perform(get("/api/categories/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
