package com.cauerast.api_service;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

final class TestApi {

  record Created(UUID benchmarkId, UUID taskId) {
  }

  private TestApi() {
  }

  static Created createBenchmark(MockMvc mvc, String... models) throws Exception {
    return createBenchmarkEva(mvc, "CONTAINS", "Paris", models);
  }

  static Created createBenchmarkEva(MockMvc mvc, String evaluationType, String criteria,
                                 String... models) throws Exception {
    String taskBody = """
                {"category":"qa","prompt":"What is the capital of France?","criteria":"%s","evaluationType":"%s"}
                """.formatted(criteria, evaluationType);
    String taskResponse = mvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(taskBody))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    String taskId = JsonPath.read(taskResponse, "$.id");

    String modelsJson = "[\"" + String.join("\",\"", models) + "\"]";
    String body = """
                {"name":"test","taskIds":["%s"],"models":%s}
                """.formatted(taskId, modelsJson);

    String benchmarkResponse = mvc.perform(post("/api/benchmarks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    String benchmarkId = JsonPath.read(benchmarkResponse, "$.id");

    return new Created(UUID.fromString(benchmarkId), UUID.fromString(taskId));
  }

  static void waitForStatus(MockMvc mvc, UUID benchmarkId, String expected) {
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
            mvc.perform(get("/api/benchmarks/" + benchmarkId))
                    .andExpect(jsonPath("$.status").value(expected)));
  }
}