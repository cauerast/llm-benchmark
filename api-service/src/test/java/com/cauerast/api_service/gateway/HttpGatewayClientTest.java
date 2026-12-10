package com.cauerast.api_service.gateway;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpGatewayClientTest {

  private MockRestServiceServer server;
  private HttpGatewayClient client;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://gateway.test");
    server = MockRestServiceServer.bindTo(builder).build();
    client = new HttpGatewayClient(builder.build());
  }

  @Test
  void shouldSendPromptAndMapResults() {
    String json = """
                {"results":[
                  {"model":"m1","success":true,"text":"Hi","inputTokens":5,"outputTokens":7,"latencyMs":120,"error":null},
                  {"model":"m2","success":false,"text":null,"inputTokens":0,"outputTokens":0,"latencyMs":30,"error":"boom"}
                ],"totalDurationMs":150}
                """;
    server.expect(requestTo("http://gateway.test/api/execute"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(jsonPath("$.prompt").value("Say hi"))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    List<GatewayModelResult> results = client.execute("Say hi", Set.of("m1", "m2"));

    assertThat(results).hasSize(2);
    assertThat(results.get(0).text()).isEqualTo("Hi");
    assertThat(results.get(0).outputTokens()).isEqualTo(7);
    assertThat(results.get(1).success()).isFalse();
    assertThat(results.get(1).error()).isEqualTo("boom");
    server.verify();
  }

  @Test
  void shouldTranslateHttpErrorToGatewayException() {
    server.expect(requestTo("http://gateway.test/api/execute"))
            .andRespond(withServerError());

    assertThatThrownBy(() -> client.execute("Say hi", Set.of("m1")))
            .isInstanceOf(GatewayException.class);
  }
}