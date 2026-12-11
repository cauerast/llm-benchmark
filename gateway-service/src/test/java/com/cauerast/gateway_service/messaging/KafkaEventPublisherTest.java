package com.cauerast.gateway_service.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaEventPublisherTest {

  @SuppressWarnings("unchecked")
  private final KafkaTemplate<String, ExecutionEvent> kafka = mock(KafkaTemplate.class);

  private final KafkaEventPublisher publisher = new KafkaEventPublisher(kafka, "executions");

  private ExecutionEvent event() {
    return new ExecutionEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
            "m", true, "hi", 1, 2, 3, null, Instant.now());
  }

  @Test
  void shouldSendWithBenchmarkIdAsKey() {
    when(kafka.send(eq("executions"), anyString(), any(ExecutionEvent.class)))
            .thenReturn(CompletableFuture.completedFuture(null));
    ExecutionEvent event = event();

    publisher.publish(event);

    verify(kafka).send("executions", event.benchmarkId().toString(), event);
  }

  @Test
  void shouldTranslateSendFailure() {
    when(kafka.send(eq("executions"), anyString(), any(ExecutionEvent.class)))
            .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

    assertThatThrownBy(() -> publisher.publish(event()))
            .isInstanceOf(EventPublishException.class);
  }
}