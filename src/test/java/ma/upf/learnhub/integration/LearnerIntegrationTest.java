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
class LearnerIntegrationTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16");
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String unique(String prefix) { return prefix + UUID.randomUUID(); }
    private String learnerBody(String first, String last, String email) throws Exception {
        return mapper.writeValueAsString(Map.of("firstName", first, "lastName", last, "email", email));
    }
    private long learner(String email) throws Exception {
        String body = mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON)
                        .content(learnerBody("Sara", "Alami", email)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.email").value(email))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asLong();
    }
    private long course() throws Exception {
        long category = mapper.readTree(mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("name", unique("Category")))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        String body = mapper.writeValueAsString(Map.of("title", unique("Course"), "description", "Test",
                "level", Level.BEGINNER, "categoryId", category, "prerequisiteIds", new long[]{}));
        return mapper.readTree(mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    @Test void createReadUpdateDeleteLearner() throws Exception {
        long id = learner(unique("sara") + "@example.com");
        mvc.perform(get("/api/learners/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Sara"));
        String email = unique("updated") + "@example.com";
        mvc.perform(put("/api/learners/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(learnerBody(" Sam ", " Test ", email)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Sam"))
                .andExpect(jsonPath("$.email").value(email));
        mvc.perform(delete("/api/learners/{id}", id)).andExpect(status().isNoContent());
    }

    @Test void duplicateEmailIsConflictAndInvalidEmailIsBadRequest() throws Exception {
        String email = unique("sara") + "@example.com"; learner(email);
        mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON)
                        .content(learnerBody("Omar", "Test", email.toUpperCase())))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON)
                        .content(learnerBody("Omar", "Test", "invalid")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
    }

    @Test void learnerWithEnrollmentsCannotBeDeleted() throws Exception {
        long learner = learner(unique("sara") + "@example.com");
        mvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("learnerId", learner, "courseId", course()))))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/learners/{id}", learner)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test void missingLearnerIsNotFound() throws Exception {
        mvc.perform(get("/api/learners/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
