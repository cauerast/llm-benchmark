package com.cauerast.api_service;

import com.cauerast.api_service.TestApi.Created;
import com.cauerast.api_service.messaging.ExecutionEvent;
import com.cauerast.api_service.repository.ExecutionRepository;
import com.cauerast.api_service.service.ExecutionIngestService;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ExecutionIngestIntegrationTest {

  @Autowired
  MockMvc mvc;

  @Autowired
  MeterRegistry meters;

  @Autowired
  ExecutionIngestService ingest;

  @Autowired
  ExecutionRepository executions;

  @Autowired
  KafkaTemplate<String, ExecutionEvent> kafka;

  private ExecutionEvent event(UUID eventId, Created c, String model) {
    return new ExecutionEvent(eventId, c.benchmarkId(), c.taskId(), model, true,
            "answer", 10, 20, 100, null, Instant.now());
  }

  @Test
  void shouldIgnoreTheSameEventDeliveredTwice() throws Exception {
    Created c = TestApi.createBenchmark(mvc, "m1");
    ExecutionEvent event = event(UUID.randomUUID(), c, "m1");

    assertThat(ingest.ingest(event)).isTrue();
    assertThat(ingest.ingest(event)).isFalse();

    assertThat(executions.countByBenchmarkId(c.benchmarkId())).isEqualTo(1);
  }

  @Test
  void shouldIgnoreEventForUnknownBenchmark() throws Exception {
    Created c = TestApi.createBenchmark(mvc, "m1");
    ExecutionEvent orphan = new ExecutionEvent(UUID.randomUUID(), UUID.randomUUID(), c.taskId(),
            "m1", true, "x", 1, 1, 1, null, Instant.now());

    assertThat(ingest.ingest(orphan)).isFalse();
  }

  @Test
  void shouldHandleDuplicatesAndConflictsArrivingThroughKafka() throws Exception {
    Created c = TestApi.createBenchmark(mvc, "m1", "m2");
    String key = c.benchmarkId().toString();

    ExecutionEvent first = event(UUID.randomUUID(), c, "m1");
    ExecutionEvent sameResultAgain = event(UUID.randomUUID(), c, "m1"); // other eventId, same (task, model)
    ExecutionEvent second = event(UUID.randomUUID(), c, "m2");

    kafka.send("executions", key, first);
    kafka.send("executions", key, first);            // exact duplicate (same eventId)
    kafka.send("executions", key, sameResultAgain);  // violates UNIQUE(benchmark, task, model)
    kafka.send("executions", key, second);

    // same key = same partition = processed in order, so when "second" is stored,
    // the duplicates before it were already handled
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
            assertThat(executions.countByBenchmarkId(c.benchmarkId())).isEqualTo(2));
  }

  @Test
  void shouldCountDuplicatesInMetrics() throws Exception {
    Created c = TestApi.createBenchmark(mvc, "m1");
    ExecutionEvent event = event(UUID.randomUUID(), c, "m1");
    double before = meters.counter("executions.duplicates").count();

    ingest.ingest(event);
    ingest.ingest(event);

    assertThat(meters.counter("executions.duplicates").count() - before).isEqualTo(1.0);
  }
}