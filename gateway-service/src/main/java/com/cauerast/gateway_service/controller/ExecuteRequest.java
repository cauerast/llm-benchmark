package com.cauerast.gateway_service.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;
import java.util.UUID;

public record ExecuteRequest(
        @NotBlank String prompt,
        @NotEmpty Set<@NotBlank String> models,
        UUID benchmarkId,
        UUID taskId) {
}