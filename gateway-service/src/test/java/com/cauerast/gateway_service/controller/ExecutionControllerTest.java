package com.cauerast.gateway_service.controller;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.domain.ModelResult;
import com.cauerast.gateway_service.exception.ModelNotFoundException;
import com.cauerast.gateway_service.service.ExecutionOrchestrator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExecutionController.class)
class ExecutionControllerTest {

  @Autowired
  MockMvc mvc;

  @MockitoBean
  ExecutionOrchestrator orchestrator;

  @Test
  void shouldReturnResults() throws Exception {
    ModelResult ok = ModelResult.success("fake", new ModelResponse("hello", 5, 7, 120));
    when(orchestrator.execute(anyString(), any(), any(), any())).thenReturn(List.of(ok));

    mvc.perform(post("/api/execute")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"prompt":"hi","models":["fake"]}
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.results[0].model").value("fake"))
            .andExpect(jsonPath("$.results[0].outputTokens").value(7))
            .andExpect(jsonPath("$.totalDurationMs").exists());
  }

  @Test
  void shouldReturn400ForEmptyPrompt() throws Exception {
    mvc.perform(post("/api/execute")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"prompt":"","models":["fake"]}
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fields.prompt").exists());
  }

  @Test
  void shouldReturn404ForUnknownModel() throws Exception {
    when(orchestrator.execute(anyString(), any(), any(), any()))
            .thenThrow(new ModelNotFoundException("x"));

    mvc.perform(post("/api/execute")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                                {"prompt":"hi","models":["x"]}
                                """))
            .andExpect(status().isNotFound());
  }
}