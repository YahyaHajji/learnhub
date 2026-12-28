package ma.upf.learnhub.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.service.LearnerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LearnerController.class)
class ErrorResponseTest {
    private static final String VALID =
            "{\"firstName\":\"Sara\",\"lastName\":\"Alami\",\"email\":\"sara@example.com\"}";

    @Autowired MockMvc mvc;
    @MockitoBean LearnerService service;

    @Test
    void invalidEmailGives400() throws Exception {
        mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("sara@example.com", "wrong")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/learners"));
    }

    @Test
    void wrongIdTypeGives400() throws Exception {
        mvc.perform(get("/api/learners/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void missingLearnerGives404() throws Exception {
        when(service.findById(9L)).thenThrow(new NotFoundException("Learner not found: 9"));

        mvc.perform(get("/api/learners/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Learner not found: 9"));
    }

    @Test
    void duplicateEmailGives409() throws Exception {
        when(service.create(any())).thenThrow(new ConflictException("Email already used"));

        mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void unexpectedErrorGives500WithoutDetails() throws Exception {
        when(service.findAll()).thenThrow(new IllegalStateException("secret detail"));

        mvc.perform(get("/api/learners"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Unexpected server error"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }
}
