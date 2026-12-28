package ma.upf.learnhub.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(@NotNull Long learnerId, @NotNull Long courseId) {}
