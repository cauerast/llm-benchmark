package com.cauerast.gateway_service.adapter;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.exception.ModelUnavailableException;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OllamaClientWireMockTest {

  @RegisterExtension
  static WireMockExtension ollama = WireMockExtension.newInstance()
          .options(wireMockConfig().dynamicPort())
          .build();

  private OllamaClient client(Duration readTimeout) {
    HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(1)).build();
    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
    factory.setReadTimeout(readTimeout);

    RestClient restClient = RestClient.builder()
            .baseUrl(ollama.baseUrl())
            .requestFactory(factory)
            .build();
    return new OllamaClient(restClient, "llama3.2:3b");
  }

  @Test
  void shouldMapAValidResponse() {
    ollama.stubFor(post(urlEqualTo("/api/chat")).willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("""
                        {"model":"llama3.2:3b","message":{"role":"assistant","content":"Paris."},"done":true,
                         "prompt_eval_count":12,"eval_count":3}
                        """)));

    ModelResponse response = client(Duration.ofSeconds(2)).call("Capital of France?");

    assertThat(response.text()).isEqualTo("Paris.");
    assertThat(response.inputTokens()).isEqualTo(12);
    assertThat(response.outputTokens()).isEqualTo(3);
    ollama.verify(postRequestedFor(urlEqualTo("/api/chat"))
            .withRequestBody(equalToJson("{\"model\":\"llama3.2:3b\",\"stream\":false}", true, true)));
  }

  @Test
  void shouldFailWhenTheServerReturns500() {
    ollama.stubFor(post(urlEqualTo("/api/chat")).willReturn(aResponse().withStatus(500)));

    assertThatThrownBy(() -> client(Duration.ofSeconds(2)).call("x"))
            .isInstanceOf(ModelUnavailableException.class);
  }

  @Test
  void shouldFailWhenTheBodyIsNotJson() {
    ollama.stubFor(post(urlEqualTo("/api/chat")).willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("this is not json")));

    assertThatThrownBy(() -> client(Duration.ofSeconds(2)).call("x"))
            .isInstanceOf(ModelUnavailableException.class);
  }

  @Test
  void shouldFailWhenTheServerIsTooSlow() {
    ollama.stubFor(post(urlEqualTo("/api/chat")).willReturn(aResponse()
            .withStatus(200)
            .withFixedDelay(1500)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"message\":{\"role\":\"assistant\",\"content\":\"late\"}}")));

    assertThatThrownBy(() -> client(Duration.ofMillis(300)).call("x"))
            .isInstanceOf(ModelUnavailableException.class);
  }
}