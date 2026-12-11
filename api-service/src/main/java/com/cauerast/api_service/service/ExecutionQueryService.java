package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Evaluation;
import com.cauerast.api_service.domain.Execution;
import com.cauerast.api_service.dto.ExecutionResponse;
import com.cauerast.api_service.dto.ModelSummary;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.repository.BenchmarkRepository;
import com.cauerast.api_service.repository.EvaluationRepository;
import com.cauerast.api_service.repository.ExecutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExecutionQueryService {

  private final BenchmarkRepository benchmarks;
  private final ExecutionRepository executions;
  private final EvaluationRepository evaluations;

  public ExecutionQueryService(BenchmarkRepository benchmarks, ExecutionRepository executions,
                               EvaluationRepository evaluations) {
    this.benchmarks = benchmarks;
    this.executions = executions;
    this.evaluations = evaluations;
  }

  @Transactional(readOnly = true)
  public List<ExecutionResponse> list(UUID benchmarkId) {
    checkExists(benchmarkId);
    List<Execution> rows = executions.findByBenchmarkIdOrderByCreatedAtAsc(benchmarkId);
    if (rows.isEmpty()) {
      return List.of();
    }

    Map<UUID, Evaluation> byExecution = evaluations
            .findByExecutionIdIn(rows.stream().map(Execution::getId).toList()).stream()
            .collect(Collectors.toMap(Evaluation::getExecutionId, Function.identity()));

    return rows.stream()
            .map(e -> ExecutionResponse.from(e, byExecution.get(e.getId())))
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