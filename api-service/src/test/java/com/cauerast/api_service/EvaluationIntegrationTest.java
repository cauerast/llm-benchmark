package com.cauerast.api_service;

import com.cauerast.api_service.TestApi.Created;
import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayModelResult;
import com.cauerast.api_service.messaging.ExecutionEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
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
class EvaluationIntegrationTest {

  @Autowired
  MockMvc mvc;

  @Autowired
  KafkaTemplate<String, ExecutionEvent> kafka;

  @MockitoBean
  GatewayClient gateway;

  /** The mocked gateway "answers" each model with the given text, publishing one event per model. */
  private void gatewayAnswers(Map<String, String> textByModel) {
    when(gateway.execute(any(), any(), anyString(), any())).thenAnswer(inv -> {
      UUID benchmarkId = inv.getArgument(0);
      UUID taskId = inv.getArgument(1);
      Set<String> models = inv.getArgument(3);
      models.forEach(model -> kafka.send("executions", benchmarkId.toString(),
              new ExecutionEvent(UUID.randomUUID(), benchmarkId, taskId, model, true,
                      textByModel.get(model), 10, 20, 100, null, Instant.now())));
      return List.of();
    });
  }

  private void runAndWaitCompleted(Created c) throws Exception {
    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/run")).andExpect(status().isAccepted());
    TestApi.waitForStatus(mvc, c.benchmarkId(), "COMPLETED");
  }

  @Test
  void shouldScoreWithContainsStrategy() throws Exception {
    gatewayAnswers(Map.of("model-a", "The capital of France is Paris.", "model-b", "I do not know."));
    Created c = TestApi.createBenchmarkEva(mvc, "CONTAINS", "Paris", "model-a", "model-b");
    runAndWaitCompleted(c);

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/evaluate"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.queued").value(2));

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
            mvc.perform(get("/api/benchmarks/" + c.benchmarkId() + "/summary"))
                    .andExpect(jsonPath("$[0].model").value("model-a"))
                    .andExpect(jsonPath("$[0].evaluated").value(1))
                    .andExpect(jsonPath("$[0].avgScore").value(1.0))
                    .andExpect(jsonPath("$[1].model").value("model-b"))
                    .andExpect(jsonPath("$[1].avgScore").value(0.0)));

    mvc.perform(get("/api/benchmarks/" + c.benchmarkId() + "/executions"))
            .andExpect(jsonPath("$[0].scoreMethod").value("CONTAINS"))
            .andExpect(jsonPath("$[0].scoreExplanation").exists());
  }

  @Test
  void shouldScoreWithJudgeStrategy() throws Exception {
    gatewayAnswers(Map.of("model-a", "A record is an immutable data class."));
    when(gateway.execute(anyString(), any())).thenReturn(List.of(
            new GatewayModelResult("llama3.2:3b", true, "{\"score\": 8, \"reason\": \"good\"}", 10, 10, 50, null)));
    Created c = TestApi.createBenchmarkEva(mvc, "JUDGE", "Immutable data carrier", "model-a");
    runAndWaitCompleted(c);

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/evaluate"))
            .andExpect(status().isAccepted());

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
            mvc.perform(get("/api/benchmarks/" + c.benchmarkId() + "/summary"))
                    .andExpect(jsonPath("$[0].avgScore").value(0.8)));
  }

  @Test
  void shouldNotDuplicateEvaluationsWhenEvaluatingTwice() throws Exception {
    gatewayAnswers(Map.of("model-a", "Paris"));
    Created c = TestApi.createBenchmarkEva(mvc, "EXACT", "Paris", "model-a");
    runAndWaitCompleted(c);

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/evaluate"))
            .andExpect(jsonPath("$.queued").value(1));

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
            mvc.perform(get("/api/benchmarks/" + c.benchmarkId() + "/summary"))
                    .andExpect(jsonPath("$[0].evaluated").value(1)));

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/evaluate"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.queued").value(0));
  }

  @Test
  void shouldRefuseToEvaluateBenchmarkThatIsNotCompleted() throws Exception {
    Created c = TestApi.createBenchmark(mvc, "model-a");

    mvc.perform(post("/api/benchmarks/" + c.benchmarkId() + "/evaluate"))
            .andExpect(status().isConflict());
  }
}