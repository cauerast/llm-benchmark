package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Benchmark;
import com.cauerast.api_service.domain.BenchmarkStatus;
import com.cauerast.api_service.domain.Execution;
import com.cauerast.api_service.dto.BenchmarkResponse;
import com.cauerast.api_service.exception.ConflictException;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayException;
import com.cauerast.api_service.gateway.GatewayModelResult;
import com.cauerast.api_service.repository.BenchmarkRepository;
import com.cauerast.api_service.repository.ExecutionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

@Service
public class BenchmarkRunner {

  private static final Logger log = LoggerFactory.getLogger(BenchmarkRunner.class);

  private final BenchmarkRepository benchmarks;
  private final ExecutionRepository executions;
  private final GatewayClient gateway;
  private final ExecutorService executor;
  private final TransactionTemplate tx;

  public BenchmarkRunner(BenchmarkRepository benchmarks, ExecutionRepository executions,
                         GatewayClient gateway, ExecutorService executor,
                         PlatformTransactionManager transactionManager) {
    this.benchmarks = benchmarks;
    this.executions = executions;
    this.gateway = gateway;
    this.executor = executor;
    this.tx = new TransactionTemplate(transactionManager);
  }

  public BenchmarkResponse start(UUID benchmarkId) {
    Started started = tx.execute(status -> {
      Benchmark benchmark = benchmarks.findById(benchmarkId)
              .orElseThrow(() -> new NotFoundException("Benchmark not found: " + benchmarkId));
      if (benchmark.getStatus() != BenchmarkStatus.PENDING) {
        throw new ConflictException(
                "Benchmark can only run when PENDING (now " + benchmark.getStatus() + ")");
      }
      benchmark.markRunning();

      List<TaskPrompt> tasks = benchmark.getTasks().stream()
              .map(t -> new TaskPrompt(t.getId(), t.getPrompt()))
              .toList();
      return new Started(BenchmarkResponse.from(benchmark), new Plan(tasks, Set.copyOf(benchmark.getModels())));
    });

    // the transaction above is already committed here: status RUNNING is saved
    executor.submit(() -> process(benchmarkId, started.plan()));
    return started.response();
  }

  private void process(UUID benchmarkId, Plan plan) {
    boolean failed = runTasks(benchmarkId, plan);
    tx.executeWithoutResult(status -> benchmarks.findById(benchmarkId).ifPresent(b -> {
      if (failed) {
        b.markFailed();
      } else {
        b.markCompleted();
      }
    }));
    log.info("Benchmark {} finished (failed={})", benchmarkId, failed);
  }

  private boolean runTasks(UUID benchmarkId, Plan plan) {
    boolean failed = false;
    try {
      for (TaskPrompt task : plan.tasks()) {
        try {
          List<Execution> rows = gateway.execute(task.prompt(), plan.models()).stream()
                  .map(r -> toExecution(benchmarkId, task.id(), r))
                  .toList();
          save(rows);
        } catch (GatewayException e) {
          log.error("Gateway failed for task {}: {}", task.id(), e.getMessage());
          failed = true;
          save(plan.models().stream()
                  .map(m -> Execution.failure(benchmarkId, task.id(), m, e.getMessage()))
                  .toList());
        }
      }
    } catch (RuntimeException e) {
      log.error("Unexpected error while running benchmark {}", benchmarkId, e);
      failed = true;
    }
    return failed;
  }

  private void save(List<Execution> rows) {
    tx.executeWithoutResult(status -> executions.saveAll(rows));
  }

  private static Execution toExecution(UUID benchmarkId, UUID taskId, GatewayModelResult r) {
    return new Execution(benchmarkId, taskId, r.model(), r.success(), r.text(),
            r.inputTokens(), r.outputTokens(), r.latencyMs(), r.error());
  }

  private record TaskPrompt(UUID id, String prompt) {
  }

  private record Plan(List<TaskPrompt> tasks, Set<String> models) {
  }

  private record Started(BenchmarkResponse response, Plan plan) {
  }
}