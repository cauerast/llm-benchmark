package com.cauerast.gateway_service.service;

import com.cauerast.gateway_service.adapter.FakeClient;
import com.cauerast.gateway_service.domain.ModelResult;
import com.cauerast.gateway_service.messaging.EventPublishException;
import com.cauerast.gateway_service.messaging.ExecutionEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionOrchestratorTest {

  private final List<ExecutionEvent> published = new ArrayList<>();
  private ExecutorService executor;
  private ExecutionService service;

  @BeforeEach
  void setUp() {
    executor = Executors.newVirtualThreadPerTaskExecutor();
    ModelRegistry registry = new ModelRegistry(List.of(
            new FakeClient("ok", 10, false),
            new FakeClient("bad", 10, true)));
    service = new ExecutionService(registry, executor, 10);
  }

  @AfterEach
  void tearDown() {
    executor.close();
  }

  @Test
  void shouldPublishOneEventPerModelWhenContextIsPresent() {
    ExecutionOrchestrator orchestrator = new ExecutionOrchestrator(service, published::add);
    UUID benchmarkId = UUID.randomUUID();
    UUID taskId = UUID.randomUUID();

    List<ModelResult> results = orchestrator.execute("hi", List.of("ok", "bad"), benchmarkId, taskId);

    assertThat(results).hasSize(2);
    assertThat(published).hasSize(2);
    assertThat(published).allMatch(e -> e.benchmarkId().equals(benchmarkId));
    assertThat(published).allMatch(e -> e.taskId().equals(taskId));
    assertThat(published).extracting(ExecutionEvent::eventId).doesNotHaveDuplicates();
    assertThat(published).extracting(ExecutionEvent::success).containsExactly(true, false);
  }

  @Test
  void shouldNotPublishWithoutContext() {
    ExecutionOrchestrator orchestrator = new ExecutionOrchestrator(service, published::add);

    orchestrator.execute("hi", List.of("ok"), null, null);

    assertThat(published).isEmpty();
  }

  @Test
  void shouldPropagatePublishFailure() {
    ExecutionOrchestrator orchestrator = new ExecutionOrchestrator(service, event -> {
      throw new EventPublishException("broker down", null);
    });

    assertThatThrownBy(() ->
            orchestrator.execute("hi", List.of("ok"), UUID.randomUUID(), UUID.randomUUID()))
            .isInstanceOf(EventPublishException.class);
  }
}