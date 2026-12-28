package ma.upf.learnhub.dto;

import jakarta.validation.constraints.NotNull;

public record ProgressRequest(@NotNull Integer progress) {}
