package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Benchmark;
import com.cauerast.api_service.domain.Task;
import com.cauerast.api_service.dto.BenchmarkRequest;
import com.cauerast.api_service.dto.BenchmarkResponse;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.repository.BenchmarkRepository;
import com.cauerast.api_service.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BenchmarkService {

  private final BenchmarkRepository benchmarks;
  private final TaskRepository tasks;

  public BenchmarkService(BenchmarkRepository benchmarks, TaskRepository tasks) {
    this.benchmarks = benchmarks;
    this.tasks = tasks;
  }

  @Transactional
  public BenchmarkResponse create(BenchmarkRequest req) {
    List<Task> found = tasks.findAllById(req.taskIds());

    if (found.size() != req.taskIds().size()) {
      Set<UUID> foundIds = found.stream().map(Task::getId).collect(Collectors.toSet());
      List<UUID> missing = req.taskIds().stream()
              .filter(id -> !foundIds.contains(id))
              .toList();
      throw new NotFoundException("Tasks not found: " + missing);
    }

    Benchmark benchmark = benchmarks.save(
            new Benchmark(req.name(), new HashSet<>(found), new HashSet<>(req.models())));
    return BenchmarkResponse.from(benchmark);
  }

  @Transactional(readOnly = true)
  public BenchmarkResponse find(UUID id) {
    return BenchmarkResponse.from(getOrThrow(id));
  }

  @Transactional(readOnly = true)
  public List<BenchmarkResponse> list() {
    return benchmarks.findAllByOrderByCreatedAtDesc().stream()
            .map(BenchmarkResponse::from)
            .toList();
  }

  @Transactional
  public void delete(UUID id) {
    benchmarks.delete(getOrThrow(id));
  }

  private Benchmark getOrThrow(UUID id) {
    return benchmarks.findById(id)
            .orElseThrow(() -> new NotFoundException("Benchmark not found: " + id));
  }
}