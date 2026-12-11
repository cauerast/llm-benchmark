package com.cauerast.api_service;

import com.cauerast.api_service.TestApi.Created;
import com.cauerast.api_service.domain.Execution;
import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayException;
import com.cauerast.api_service.messaging.ExecutionEvent;
import com.cauerast.api_service.repository.ExecutionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BenchmarkRunIntegrationTest {

  @Autowired
  MockMvc mvc;

  @Autowired
  KafkaTemplate<String, ExecutionEvent> kafka;

  @Autowired
  ExecutionRepository executions;

  @MockitoBean
  GatewayClient gateway;

  /** Makes the mocked gateway behave like the real one: it publishes one event per model. */
  private void gatewayPublishesSuccessForEveryModel() {
    when(gateway.execute(any(), any(), anyString(), any())).thenAnswer(inv -> {
      UUID benchmarkId = inv.getArgument(0);
      UUID taskId = inv.getArgument(1);
      Set<String> models = inv.getArgument(3);
      models.forEach(model -> kafka.send("executions", benchmarkId.toString(),
              new ExecutionEvent(UUID.randomUUID(), benchmarkId, taskId, model, true,
                      "Paris", 1_000_000, 500_000, 120, null, Instant.now())));
      return List.of();
    });
  }

  @Test
  void shouldRunBenchmarkThroughKafkaAndStoreExecutionsWithCost() throws Exception {
    gatewayPublishesSuccessForEveryModel();
    Created c = TestApi.createBenchmark(mvc, "fake-fast", "model-a");

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/run"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.status").value("RUNNING"));

    TestApi.waitForStatus(mvc, c.benchmarkId(), "COMPLETED");

    List<Execution> rows = executions.findByBenchmarkIdOrderByCreatedAtAsc(c.benchmarkId());
    assertThat(rows).hasSize(2);

    Execution priced = rows.stream().filter(r -> r.getModel().equals("fake-fast")).findFirst().orElseThrow();
    Execution unpriced = rows.stream().filter(r -> r.getModel().equals("model-a")).findFirst().orElseThrow();
    assertThat(priced.getCostUsd()).isEqualByComparingTo("0.30");   // 0.10 + 0.5 x 0.40
    assertThat(unpriced.getCostUsd()).isEqualByComparingTo("0");    // no price registered

    mvc.perform(get("/api/benchmarks/" + c.benchmarkId() + "/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  void shouldMarkBenchmarkFailedWhenGatewayIsDown() throws Exception {
    when(gateway.execute(any(), any(), anyString(), any()))
            .thenThrow(new GatewayException("connection refused", null));
    Created c = TestApi.createBenchmark(mvc, "model-a");

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/run"))
            .andExpect(status().isAccepted());

    TestApi.waitForStatus(mvc, c.benchmarkId(), "FAILED");

    mvc.perform(get("/api/benchmarks/" + c.benchmarkId() + "/executions"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].success").value(false))
            .andExpect(jsonPath("$[0].error").value("connection refused"));
  }

  @Test
  void shouldNotRunTheSameBenchmarkTwice() throws Exception {
    when(gateway.execute(any(), any(), anyString(), any())).thenReturn(List.of());
    Created c = TestApi.createBenchmark(mvc, "model-a");

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/run"))
            .andExpect(status().isAccepted());

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/run"))
            .andExpect(status().isConflict());
  }
}