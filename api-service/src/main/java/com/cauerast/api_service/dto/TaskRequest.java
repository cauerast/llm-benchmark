package com.cauerast.api_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest (
        @NotBlank @Size(max=50) String category,
        @NotBlank String prompt,
        String criteria
){}
