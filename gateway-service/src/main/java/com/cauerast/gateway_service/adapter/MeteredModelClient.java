package com.cauerast.gateway_service.adapter;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.port.ModelClient;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

public class MeteredModelClient implements ModelClient {

  private final ModelClient delegate;
  private final MeterRegistry meters;

  public MeteredModelClient(ModelClient delegate, MeterRegistry meters) {
    this.delegate = delegate;
    this.meters = meters;
  }

  @Override
  public String name() {
    return delegate.name();
  }

  @Override
  public ModelResponse call(String prompt) {
    String model = delegate.name();
    Timer.Sample sample = Timer.start(meters);
    try {
      ModelResponse response = delegate.call(prompt);
      sample.stop(timer(model, "success"));
      meters.counter("llm.tokens", "model", model, "direction", "input")
              .increment(response.inputTokens());
      meters.counter("llm.tokens", "model", model, "direction", "output")
              .increment(response.outputTokens());
      return response;
    } catch (RuntimeException e) {
      sample.stop(timer(model, "error"));
      meters.counter("llm.errors", "model", model).increment();
      throw e;
    }
  }

  private Timer timer(String model, String outcome) {
    return Timer.builder("llm.call.duration")
            .description("Duration of one call to a model")
            .tag("model", model)
            .tag("outcome", outcome)
            .publishPercentileHistogram()
            .register(meters);
  }
}