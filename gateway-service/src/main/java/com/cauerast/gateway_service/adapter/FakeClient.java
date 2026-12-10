package com.cauerast.gateway_service.adapter;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.exception.ModelUnavailableException;
import com.cauerast.gateway_service.port.ModelClient;

public class FakeClient implements ModelClient {

  private final String name;
  private final long latencyMs;
  private final boolean failing;

  public FakeClient(String name, long latencyMs, boolean failing) {
    this.name = name;
    this.latencyMs = latencyMs;
    this.failing = failing;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public ModelResponse call(String prompt) {
    try {
      Thread.sleep(latencyMs);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ModelUnavailableException("Call interrupted (" + name + ")", e);
    }
    if (failing) {
      throw new ModelUnavailableException("Simulated failure (" + name + ")");
    }
    int inputTokens = Math.max(1, prompt.length() / 4);
    return new ModelResponse("Simulated answer from " + name, inputTokens, 10, latencyMs);
  }
}