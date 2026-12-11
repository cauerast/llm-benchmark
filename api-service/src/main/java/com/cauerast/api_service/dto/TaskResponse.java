package com.cauerast.api_service.dto;

import com.cauerast.api_service.domain.EvaluationType;
import com.cauerast.api_service.domain.Task;

import java.time.Instant;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        String category,
        String prompt,
        String criteria,
        EvaluationType evaluationType,
        Instant createdAt) {

  public static TaskResponse from(Task t) {
    return new TaskResponse(
            t.getId(), t.getCategory(), t.getPrompt(), t.getCriteria(),
            t.getEvaluationType(), t.getCreatedAt());
  }
}