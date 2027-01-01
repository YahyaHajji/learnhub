package ma.upf.learnhub.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
class CourseIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db =
            new PostgreSQLContainer<>("postgres:16");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createCategory() throws Exception {

        String response = mockMvc.perform(
                post("/api/categories")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(
                        Map.of("name", "DevOps-" + UUID.randomUUID())
                    )))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    private String courseBody(
            String title, long categoryId, List<Long> prerequisites)
            throws Exception {

        return objectMapper.writeValueAsString(Map.of(
                "title", title,
                "description", "Integration testing",
                "level", "BEGINNER",
                "categoryId", categoryId,
                "prerequisiteIds", prerequisites
        ));
    }

    private long createCourse(
            String title, long categoryId, List<Long> prerequisites)
            throws Exception {

        String response = mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(courseBody(title, categoryId, prerequisites)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(title))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void shouldCreateCourse() throws Exception {
        createCourse("Docker", createCategory(), List.of());
    }

    @Test
    void shouldReadCourse() throws Exception {
        long id = createCourse("Java", createCategory(), List.of());

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java"));
    }

    @Test
    void shouldUpdateCourse() throws Exception {
        long categoryId = createCategory();
        long id = createCourse("Java", categoryId, List.of());

        mockMvc.perform(put("/api/courses/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(courseBody("Java Advanced", categoryId, List.of())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Advanced"));

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(jsonPath("$.title").value("Java Advanced"));
    }

    @Test
    void shouldDeleteCourse() throws Exception {
        long id = createCourse("Spring Boot", createCategory(), List.of());

        mockMvc.perform(delete("/api/courses/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSearchCourses() throws Exception {
        long categoryId = createCategory();

        createCourse("Docker", categoryId, List.of());
        createCourse("Java", categoryId, List.of());

        mockMvc.perform(get("/api/courses")
                .param("title", "docker")
                .param("level", "BEGINNER")
                .param("categoryId", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Docker"));
    }

    @Test
    void shouldReturn400ForInvalidCourse() throws Exception {
        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404ForUnknownCourse() throws Exception {
        mockMvc.perform(get("/api/courses/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn409WhenCourseIsPrerequisite() throws Exception {
        long categoryId = createCategory();

        long prerequisite = createCourse(
                "Java Basics", categoryId, List.of());

        createCourse(
                "Spring Boot", categoryId, List.of(prerequisite));

        mockMvc.perform(delete("/api/courses/{id}", prerequisite))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturn409WhenCourseHasEnrollments() throws Exception {
        long categoryId = createCategory();
        long courseId = createCourse("Enrolled " + UUID.randomUUID(), categoryId, List.of());
        String learnerJson = mockMvc.perform(post("/api/learners")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("firstName", "Sara", "lastName", "Alami",
                                "email", UUID.randomUUID() + "@example.com"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long learnerId = objectMapper.readTree(learnerJson).get("id").asLong();

        mockMvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("learnerId", learnerId, "courseId", courseId))))
                .andExpect(status().isCreated());
        mockMvc.perform(delete("/api/courses/{id}", courseId)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectPrerequisiteCycle() throws Exception {
        long categoryId = createCategory();
        long first = createCourse("First " + UUID.randomUUID(), categoryId, List.of());
        long second = createCourse("Second " + UUID.randomUUID(), categoryId, List.of(first));

        mockMvc.perform(put("/api/courses/{id}", first).contentType(MediaType.APPLICATION_JSON)
                        .content(courseBody("First updated", categoryId, List.of(second))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
    }
}
