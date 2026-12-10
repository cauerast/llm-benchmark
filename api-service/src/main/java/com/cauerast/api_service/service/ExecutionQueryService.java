package com.cauerast.api_service.service;

import com.cauerast.api_service.dto.ExecutionResponse;
import com.cauerast.api_service.dto.ModelSummary;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.repository.BenchmarkRepository;
import com.cauerast.api_service.repository.ExecutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ExecutionQueryService {

  private final BenchmarkRepository benchmarks;
  private final ExecutionRepository executions;

  public ExecutionQueryService(BenchmarkRepository benchmarks, ExecutionRepository executions) {
    this.benchmarks = benchmarks;
    this.executions = executions;
  }

  @Transactional(readOnly = true)
  public List<ExecutionResponse> list(UUID benchmarkId) {
    checkExists(benchmarkId);
    return executions.findByBenchmarkIdOrderByCreatedAtAsc(benchmarkId).stream()
            .map(ExecutionResponse::from)
            .toList();
  }

  @Transactional(readOnly = true)
  public List<ModelSummary> summary(UUID benchmarkId) {
    checkExists(benchmarkId);
    return executions.summarize(benchmarkId);
  }

  private void checkExists(UUID benchmarkId) {
    if (!benchmarks.existsById(benchmarkId)) {
      throw new NotFoundException("Benchmark not found: " + benchmarkId);
    }
  }
}