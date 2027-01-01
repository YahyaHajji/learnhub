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
class EnrollmentIntegrationTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16");
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String unique(String prefix) { return prefix + UUID.randomUUID(); }
    private long learner() throws Exception {
        String body = mapper.writeValueAsString(Map.of("firstName", "Sara", "lastName", "Alami",
                "email", unique("sara") + "@example.com"));
        return mapper.readTree(mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
    }
    private long category() throws Exception {
        String body = mapper.writeValueAsString(Map.of("name", unique("Category")));
        return mapper.readTree(mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
    }
    private long course(long categoryId, String title, Long... prerequisites) throws Exception {
        String body = mapper.writeValueAsString(Map.of("title", title, "description", "Test", "level", Level.BEGINNER,
                "categoryId", categoryId, "prerequisiteIds", prerequisites));
        return mapper.readTree(mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
    }
    private long enrollment(long learner, long course) throws Exception {
        String body = mapper.writeValueAsString(Map.of("learnerId", learner, "courseId", course));
        return mapper.readTree(mvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.progress").value(0))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    @Test void createReadPatchProgressAndDeleteEnrollment() throws Exception {
        long id = enrollment(learner(), course(category(), unique("Course")));
        mvc.perform(get("/api/enrollments/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(patch("/api/enrollments/{id}/progress", id).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("progress", 65))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.progress").value(65));
        mvc.perform(delete("/api/enrollments/{id}", id)).andExpect(status().isNoContent());
    }

    @Test void duplicateEnrollmentIsConflictAndProgressMustBeInRange() throws Exception {
        long learner = learner(); long course = course(category(), unique("Course")); long id = enrollment(learner, course);
        mvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("learnerId", learner, "courseId", course))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        for (int progress : new int[]{-1, 101}) {
            mvc.perform(patch("/api/enrollments/{id}/progress", id).contentType(MediaType.APPLICATION_JSON)
                            .content(mapper.writeValueAsString(Map.of("progress", progress))))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        }
        mvc.perform(patch("/api/enrollments/{id}/progress", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test void prerequisitesMustBeCompletedAtOneHundredPercent() throws Exception {
        long category = category(); long learner = learner();
        long prerequisite = course(category, unique("Prerequisite"));
        long advanced = course(category, unique("Advanced"), prerequisite);
        mvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("learnerId", learner, "courseId", advanced))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        long prerequisiteEnrollment = enrollment(learner, prerequisite);
        mvc.perform(patch("/api/enrollments/{id}/progress", prerequisiteEnrollment).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("progress", 99))))
                .andExpect(status().isOk());
        mvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("learnerId", learner, "courseId", advanced))))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/enrollments/{id}/progress", prerequisiteEnrollment).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("progress", 100))))
                .andExpect(status().isOk());
        enrollment(learner, advanced);
    }

    @Test void missingEnrollmentIsNotFound() throws Exception {
        mvc.perform(get("/api/enrollments/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
