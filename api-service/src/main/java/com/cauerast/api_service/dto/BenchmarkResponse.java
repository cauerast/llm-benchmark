package com.cauerast.api_service.dto;

import com.cauerast.api_service.domain.Benchmark;
import com.cauerast.api_service.domain.BenchmarkStatus;
import com.cauerast.api_service.domain.Task;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record BenchmarkResponse (
        UUID id,
        String name,
        BenchmarkStatus status,
        Instant createdAt,
        Set<UUID> taskIds,
        Set<String> models
){
  public static BenchmarkResponse from(Benchmark b){
    return new BenchmarkResponse(
            b.getId(),
            b.getName(),
            b.getStatus(),
            b.getCreatedAt(),
            b.getTasks().stream().map(Task::getId).collect(Collectors.toSet()),
            Set.copyOf(b.getModels())
    );
  }
}
