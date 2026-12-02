package com.cauerast.api_service;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BenchmarkApiIntegrationTest {

  @Autowired
  MockMvc mvc;

  @Test
  void shouldCreateTask() throws Exception {
    mvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"category":"summary","prompt":"Summarize the text","criteria":"two sentences"}
                                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.category").value("summary"));
  }

  @Test
  void shouldRejectTaskWithoutPrompt() throws Exception {
    mvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"category":"summary","prompt":""}
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fields.prompt").exists());
  }

  @Test
  void shouldCreateAndFetchBenchmark() throws Exception {
    String taskId = createTask();

    String body = """
                {"name":"test","taskIds":["%s"],"models":["llama3.2:3b"]}
                """.formatted(taskId);

    String created = mvc.perform(post("/api/benchmarks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

    String id = JsonPath.read(created, "$.id");

    mvc.perform(get("/api/benchmarks/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("test"))
            .andExpect(jsonPath("$.models[0]").value("llama3.2:3b"));
  }

  @Test
  void shouldReturn404ForUnknownBenchmark() throws Exception {
    mvc.perform(get("/api/benchmarks/" + UUID.randomUUID()))
            .andExpect(status().isNotFound());
  }

  @Test
  void shouldNotAllowDeletingTaskInUse() throws Exception {
    String taskId = createTask();

    mvc.perform(post("/api/benchmarks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"name":"in use","taskIds":["%s"],"models":["model-x"]}
                                """.formatted(taskId)))
            .andExpect(status().isCreated());

    mvc.perform(delete("/api/tasks/" + taskId))
            .andExpect(status().isConflict());
  }

  private String createTask() throws Exception {
    String response = mvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"category":"qa","prompt":"What is the capital of France?","criteria":"Paris"}
                                """))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    return JsonPath.read(response, "$.id");
  }
}