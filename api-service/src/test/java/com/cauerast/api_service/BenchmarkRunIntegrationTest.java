package com.cauerast.api_service;

import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayException;
import com.cauerast.api_service.gateway.GatewayModelResult;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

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
class BenchmarkRunIntegrationTest {

  @Autowired
  MockMvc mvc;

  @MockitoBean
  GatewayClient gateway;

  @Test
  void shouldRunBenchmarkAndStoreExecutions() throws Exception {
    when(gateway.execute(anyString(), any())).thenReturn(List.of(
            new GatewayModelResult("model-a", true, "Paris", 8, 3, 120, null),
            new GatewayModelResult("model-b", false, null, 0, 0, 40, "timeout")));

    String benchmarkId = createBenchmark("model-a", "model-b");

    mvc.perform(post("/api/benchmarks/" + benchmarkId + "/run"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.status").value("RUNNING"));

    waitForStatus(benchmarkId, "COMPLETED");

    mvc.perform(get("/api/benchmarks/" + benchmarkId + "/executions"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

    mvc.perform(get("/api/benchmarks/" + benchmarkId + "/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].model").value("model-a"))
            .andExpect(jsonPath("$[0].succeeded").value(1))
            .andExpect(jsonPath("$[1].model").value("model-b"))
            .andExpect(jsonPath("$[1].succeeded").value(0));
  }

  @Test
  void shouldMarkBenchmarkFailedWhenGatewayIsDown() throws Exception {
    when(gateway.execute(anyString(), any()))
            .thenThrow(new GatewayException("connection refused", null));

    String benchmarkId = createBenchmark("model-a");

    mvc.perform(post("/api/benchmarks/" + benchmarkId + "/run"))
            .andExpect(status().isAccepted());

    waitForStatus(benchmarkId, "FAILED");

    mvc.perform(get("/api/benchmarks/" + benchmarkId + "/executions"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].success").value(false))
            .andExpect(jsonPath("$[0].error").value("connection refused"));
  }

  @Test
  void shouldNotRunTheSameBenchmarkTwice() throws Exception {
    when(gateway.execute(anyString(), any())).thenReturn(List.of(
            new GatewayModelResult("model-a", true, "ok", 1, 1, 10, null)));

    String benchmarkId = createBenchmark("model-a");

    mvc.perform(post("/api/benchmarks/" + benchmarkId + "/run"))
            .andExpect(status().isAccepted());
    waitForStatus(benchmarkId, "COMPLETED");

    mvc.perform(post("/api/benchmarks/" + benchmarkId + "/run"))
            .andExpect(status().isConflict());
  }

  private void waitForStatus(String benchmarkId, String expected) {
    await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
            mvc.perform(get("/api/benchmarks/" + benchmarkId))
                    .andExpect(jsonPath("$.status").value(expected)));
  }

  private String createBenchmark(String... models) throws Exception {
    String taskResponse = mvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"category":"qa","prompt":"What is the capital of France?","criteria":"Paris"}
                                """))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    String taskId = JsonPath.read(taskResponse, "$.id");

    String modelsJson = "[\"" + String.join("\",\"", models) + "\"]";
    String body = """
                {"name":"run test","taskIds":["%s"],"models":%s}
                """.formatted(taskId, modelsJson);

    String benchmarkResponse = mvc.perform(post("/api/benchmarks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    return JsonPath.read(benchmarkResponse, "$.id");
  }
}