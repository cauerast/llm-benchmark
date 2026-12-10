package com.cauerast.gateway_service.adapter;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.exception.ModelUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OllamaClientTest {

  private MockRestServiceServer server;
  private OllamaClient client;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://ollama.test");
    server = MockRestServiceServer.bindTo(builder).build();
    client = new OllamaClient(builder.build(), "llama3.2:3b");
  }

  @Test
  void shouldMapTextAndTokens() {
    String json = """
                {"model":"llama3.2:3b","message":{"role":"assistant","content":"Hello!"},
                 "done":true,"prompt_eval_count":12,"eval_count":34}
                """;
    server.expect(requestTo("http://ollama.test/api/chat"))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    ModelResponse response = client.call("Say hi");

    assertThat(response.text()).isEqualTo("Hello!");
    assertThat(response.inputTokens()).isEqualTo(12);
    assertThat(response.outputTokens()).isEqualTo(34);
    assertThat(response.latencyMs()).isGreaterThanOrEqualTo(0);
    server.verify();
  }

  @Test
  void shouldTranslateHttpErrorToModelUnavailable() {
    server.expect(requestTo("http://ollama.test/api/chat"))
            .andRespond(withServerError());

    assertThatThrownBy(() -> client.call("Say hi"))
            .isInstanceOf(ModelUnavailableException.class);
  }
}