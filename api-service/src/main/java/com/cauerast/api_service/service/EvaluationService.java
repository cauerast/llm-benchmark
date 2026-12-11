package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Benchmark;
import com.cauerast.api_service.domain.BenchmarkStatus;
import com.cauerast.api_service.domain.Evaluation;
import com.cauerast.api_service.domain.EvaluationType;
import com.cauerast.api_service.domain.Execution;
import com.cauerast.api_service.domain.Task;
import com.cauerast.api_service.dto.EvaluationStarted;
import com.cauerast.api_service.evaluation.EvaluationInput;
import com.cauerast.api_service.evaluation.Evaluator;
import com.cauerast.api_service.evaluation.Score;
import com.cauerast.api_service.exception.ConflictException;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.repository.BenchmarkRepository;
import com.cauerast.api_service.repository.EvaluationRepository;
import com.cauerast.api_service.repository.ExecutionRepository;
import com.cauerast.api_service.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EvaluationService {

  private static final Logger log = LoggerFactory.getLogger(EvaluationService.class);

  private final BenchmarkRepository benchmarks;
  private final ExecutionRepository executions;
  private final TaskRepository tasks;
  private final EvaluationRepository evaluations;
  private final Map<EvaluationType, Evaluator> evaluators;
  private final ExecutorService executor;
  private final TransactionTemplate tx;

  public EvaluationService(BenchmarkRepository benchmarks, ExecutionRepository executions,
                           TaskRepository tasks, EvaluationRepository evaluations,
                           List<Evaluator> evaluatorList, ExecutorService executor,
                           PlatformTransactionManager transactionManager) {
    this.benchmarks = benchmarks;
    this.executions = executions;
    this.tasks = tasks;
    this.evaluations = evaluations;
    this.evaluators = evaluatorList.stream()
            .collect(Collectors.toMap(Evaluator::type, Function.identity()));
    this.executor = executor;
    this.tx = new TransactionTemplate(transactionManager);
  }

  public EvaluationStarted start(UUID benchmarkId) {
    List<WorkItem> items = tx.execute(status -> {
      Benchmark benchmark = benchmarks.findById(benchmarkId)
              .orElseThrow(() -> new NotFoundException("Benchmark not found: " + benchmarkId));
      if (benchmark.getStatus() != BenchmarkStatus.COMPLETED) {
        throw new ConflictException(
                "Benchmark can only be evaluated when COMPLETED (now " + benchmark.getStatus() + ")");
      }
      return collectWork(benchmarkId);
    });

    if (!items.isEmpty()) {
      executor.submit(() -> evaluateAll(benchmarkId, items));
    }
    return new EvaluationStarted(benchmarkId, items.size());
  }

  private List<WorkItem> collectWork(UUID benchmarkId) {
    List<Execution> successes = executions.findByBenchmarkIdAndSuccessTrue(benchmarkId);
    Set<UUID> alreadyEvaluated = new HashSet<>(evaluations.findEvaluatedExecutionIds(benchmarkId));

    Set<UUID> taskIds = successes.stream().map(Execution::getTaskId).collect(Collectors.toSet());
    Map<UUID, Task> taskById = tasks.findAllById(taskIds).stream()
            .collect(Collectors.toMap(Task::getId, Function.identity()));

    return successes.stream()
            .filter(e -> !alreadyEvaluated.contains(e.getId()))
            .map(e -> {
              Task task = taskById.get(e.getTaskId());
              return new WorkItem(e.getId(), task.getEvaluationType(),
                      new EvaluationInput(task.getPrompt(), task.getCriteria(), e.getResponseText()));
            })
            .toList();
  }

  private void evaluateAll(UUID benchmarkId, List<WorkItem> items) {
    int saved = 0;
    int skipped = 0;
    for (WorkItem item : items) {
      try {
        Score score = evaluators.get(item.type()).evaluate(item.input());
        tx.executeWithoutResult(status -> evaluations.save(new Evaluation(
                item.executionId(), item.type(), score.value(), score.explanation())));
        saved++;
      } catch (RuntimeException e) {
        skipped++;
        log.warn("Skipped evaluation of execution {}: {}", item.executionId(), e.getMessage());
      }
    }
    log.info("Benchmark {} evaluated: {} saved, {} skipped", benchmarkId, saved, skipped);
  }

  private record WorkItem(UUID executionId, EvaluationType type, EvaluationInput input) {
  }
}