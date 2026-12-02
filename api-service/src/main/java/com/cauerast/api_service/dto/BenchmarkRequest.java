package com.cauerast.api_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record BenchmarkRequest(
        @NotBlank @Size(max = 120) String name,
        @NotEmpty Set<UUID> taskIds,
        @NotEmpty Set<@NotBlank @Size(max = 100) String> models) {
}