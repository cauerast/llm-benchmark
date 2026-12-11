package com.cauerast.api_service.gateway;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class HttpGatewayClient implements GatewayClient {

  private final RestClient http;

  public HttpGatewayClient(RestClient http) {
    this.http = http;
  }

  @Override
  public List<GatewayModelResult> execute(String prompt, Set<String> models) {
    return execute(null, null, prompt, models);
  }

  @Override
  public List<GatewayModelResult> execute(UUID benchmarkId, UUID taskId, String prompt,
                                          Set<String> models) {
    GatewayExecuteResponse response;
    try {
      response = http.post()
              .uri("/api/execute")
              .body(new GatewayExecuteRequest(benchmarkId, taskId, prompt, models))
              .retrieve()
              .body(GatewayExecuteResponse.class);
    } catch (RestClientException e) {
      throw new GatewayException("Gateway call failed: " + e.getMessage(), e);
    }

    if (response == null || response.results() == null) {
      throw new GatewayException("Gateway returned an empty response", null);
    }
    return response.results();
  }
}