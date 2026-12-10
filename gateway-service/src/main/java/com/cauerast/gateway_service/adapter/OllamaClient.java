package com.cauerast.gateway_service.adapter;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.exception.ModelUnavailableException;
import com.cauerast.gateway_service.port.ModelClient;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

public class OllamaClient implements ModelClient {

  private final RestClient http;
  private final String model;

  public OllamaClient(RestClient http, String model) {
    this.http = http;
    this.model = model;
  }

  @Override
  public String name() {
    return model;
  }

  @Override
  public ModelResponse call(String prompt) {
    long start = System.nanoTime();

    OllamaChatResponse response;
    try {
      response = http.post()
              .uri("/api/chat")
              .body(new OllamaChatRequest(
                      model, false, List.of(new OllamaChatRequest.Message("user", prompt))))
              .retrieve()
              .body(OllamaChatResponse.class);
    } catch (RestClientException e) {
      throw new ModelUnavailableException("Failed to call Ollama (" + model + ")", e);
    }

    if (response == null || response.message() == null) {
      throw new ModelUnavailableException("Empty response from Ollama (" + model + ")");
    }

    long latencyMs = (System.nanoTime() - start) / 1_000_000;
    return new ModelResponse(
            response.message().content(),
            valueOrZero(response.promptEvalCount()),
            valueOrZero(response.evalCount()),
            latencyMs);
  }

  private static int valueOrZero(Integer n) {
    return n == null ? 0 : n;
  }
}