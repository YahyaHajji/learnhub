package ma.upf.learnhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import ma.upf.learnhub.domain.Level;

public record CourseRequest(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @NotNull Level level,
        @NotNull Long categoryId,
        Set<@NotNull Long> prerequisiteIds) {}
