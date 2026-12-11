package com.cauerast.api_service.controller;

import com.cauerast.api_service.dto.BenchmarkRequest;
import com.cauerast.api_service.dto.BenchmarkResponse;
import com.cauerast.api_service.dto.EvaluationStarted;
import com.cauerast.api_service.dto.ExecutionResponse;
import com.cauerast.api_service.dto.ModelSummary;
import com.cauerast.api_service.service.BenchmarkRunner;
import com.cauerast.api_service.service.BenchmarkService;
import com.cauerast.api_service.service.EvaluationService;
import com.cauerast.api_service.service.ExecutionQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/benchmarks")
public class BenchmarkController {

  private final BenchmarkService service;
  private final BenchmarkRunner runner;
  private final ExecutionQueryService queries;
  private final EvaluationService evaluation;

  public BenchmarkController(BenchmarkService service, BenchmarkRunner runner,
                             ExecutionQueryService queries, EvaluationService evaluation) {
    this.service = service;
    this.runner = runner;
    this.queries = queries;
    this.evaluation = evaluation;
  }

  @GetMapping
  public List<BenchmarkResponse> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  public BenchmarkResponse find(@PathVariable UUID id) {
    return service.find(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public BenchmarkResponse create(@Valid @RequestBody BenchmarkRequest req) {
    return service.create(req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    service.delete(id);
  }

  @PostMapping("/{id}/run")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public BenchmarkResponse run(@PathVariable UUID id) {
    return runner.start(id);
  }

  @PostMapping("/{id}/evaluate")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public EvaluationStarted evaluate(@PathVariable UUID id) {
    return evaluation.start(id);
  }

  @GetMapping("/{id}/executions")
  public List<ExecutionResponse> executions(@PathVariable UUID id) {
    return queries.list(id);
  }

  @GetMapping("/{id}/summary")
  public List<ModelSummary> summary(@PathVariable UUID id) {
    return queries.summary(id);
  }
}