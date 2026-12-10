package com.cauerast.gateway_service.service;

import com.cauerast.gateway_service.adapter.FakeClient;
import com.cauerast.gateway_service.domain.ModelResult;
import com.cauerast.gateway_service.exception.ModelNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionServiceTest {

  private ExecutorService executor;
  private ModelRegistry registry;

  @BeforeEach
  void setUp() {
    executor = Executors.newVirtualThreadPerTaskExecutor();
    registry = new ModelRegistry(List.of(
            new FakeClient("a", 300, false),
            new FakeClient("b", 300, false),
            new FakeClient("c", 300, false),
            new FakeClient("broken", 100, true)));
  }

  @AfterEach
  void tearDown() {
    executor.close();
  }

  @Test
  void shouldRunInParallel() {
    ExecutionService service = new ExecutionService(registry, executor, 10);

    long start = System.nanoTime();
    List<ModelResult> results = service.execute("hi", List.of("a", "b", "c"));
    long ms = (System.nanoTime() - start) / 1_000_000;

    assertThat(results).hasSize(3).allMatch(ModelResult::success);
    assertThat(ms).isLessThan(800); // sequential would be ~900
  }

  @Test
  void shouldRespectConcurrencyLimit() {
    ExecutionService service = new ExecutionService(registry, executor, 1);

    long start = System.nanoTime();
    service.execute("hi", List.of("a", "b", "c"));
    long ms = (System.nanoTime() - start) / 1_000_000;

    assertThat(ms).isGreaterThanOrEqualTo(850); // one at a time: ~900
  }

  @Test
  void oneFailingModelShouldNotBreakTheOthers() {
    ExecutionService service = new ExecutionService(registry, executor, 10);

    List<ModelResult> results = service.execute("hi", List.of("a", "broken"));

    assertThat(results).hasSize(2);
    assertThat(results.get(0).success()).isTrue();
    assertThat(results.get(1).success()).isFalse();
    assertThat(results.get(1).error()).contains("broken");
  }

  @Test
  void shouldFailFastWhenModelDoesNotExist() {
    ExecutionService service = new ExecutionService(registry, executor, 10);

    assertThatThrownBy(() -> service.execute("hi", List.of("a", "does-not-exist")))
            .isInstanceOf(ModelNotFoundException.class);
  }
}