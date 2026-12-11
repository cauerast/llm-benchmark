package com.cauerast.api_service.dto;

import java.util.UUID;

public record EvaluationStarted(UUID benchmarkId, int queued) {
}