package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Benchmark;
import com.cauerast.api_service.domain.BenchmarkStatus;
import com.cauerast.api_service.domain.Execution;
import com.cauerast.api_service.domain.ModelPrice;
import com.cauerast.api_service.messaging.ExecutionEvent;
import com.cauerast.api_service.repository.BenchmarkRepository;
import com.cauerast.api_service.repository.ExecutionRepository;
import com.cauerast.api_service.repository.ModelPriceRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ExecutionIngestService {

  private static final Logger log = LoggerFactory.getLogger(ExecutionIngestService.class);

  private final BenchmarkRepository benchmarks;
  private final ExecutionRepository executions;
  private final ModelPriceRepository prices;
  private final CostCalculator calculator;
  private final MeterRegistry meters;

  public ExecutionIngestService(BenchmarkRepository benchmarks, ExecutionRepository executions,
                                ModelPriceRepository prices, CostCalculator calculator,
                                MeterRegistry meters) {
    this.benchmarks = benchmarks;
    this.executions = executions;
    this.prices = prices;
    this.calculator = calculator;
    this.meters = meters;
  }

  @Transactional
  public boolean ingest(ExecutionEvent event) {
    if (executions.existsByEventId(event.eventId())) {
      log.info("Duplicate event {} ignored", event.eventId());
      meters.counter("executions.duplicates").increment();
      return false;
    }

    Benchmark benchmark = benchmarks.findById(event.benchmarkId()).orElse(null);
    if (benchmark == null) {
      log.warn("Event {} refers to unknown benchmark {}; ignored",
              event.eventId(), event.benchmarkId());
      meters.counter("executions.orphans").increment();
      return false;
    }

    ModelPrice price = prices.findById(event.model()).orElse(null);
    if (price == null) {
      log.warn("No price registered for model '{}'; cost is 0", event.model());
    }
    BigDecimal cost = calculator.calculate(price, event.inputTokens(), event.outputTokens());

    executions.saveAndFlush(new Execution(
            event.eventId(), event.benchmarkId(), event.taskId(), event.model(),
            event.success(), event.text(), event.inputTokens(), event.outputTokens(),
            event.latencyMs(), event.error(), cost));

    meters.counter("executions.ingested",
            "model", event.model(), "success", String.valueOf(event.success())).increment();
    meters.counter("llm.cost.usd", "model", event.model()).increment(cost.doubleValue());

    completeIfFinished(benchmark);
    return true;
  }

  private void completeIfFinished(Benchmark benchmark) {
    if (benchmark.getStatus() != BenchmarkStatus.RUNNING) {
      return;
    }
    long expected = (long) benchmark.getTasks().size() * benchmark.getModels().size();
    long received = executions.countByBenchmarkId(benchmark.getId());
    if (received >= expected) {
      benchmark.markCompleted();
    }
  }
}