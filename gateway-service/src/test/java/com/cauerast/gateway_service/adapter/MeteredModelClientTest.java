package com.cauerast.gateway_service.adapter;

import com.cauerast.gateway_service.exception.ModelUnavailableException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeteredModelClientTest {

  private final SimpleMeterRegistry meters = new SimpleMeterRegistry();

  @Test
  void shouldRecordDurationAndTokensOnSuccess() {
    MeteredModelClient client = new MeteredModelClient(new FakeClient("m1", 20, false), meters);

    client.call("a prompt with some words in it");

    assertThat(meters.get("llm.call.duration").tag("model", "m1").tag("outcome", "success")
            .timer().count()).isEqualTo(1);
    assertThat(meters.get("llm.tokens").tag("model", "m1").tag("direction", "output")
            .counter().count()).isEqualTo(10.0);
    assertThat(meters.get("llm.tokens").tag("model", "m1").tag("direction", "input")
            .counter().count()).isGreaterThan(0.0);
  }

  @Test
  void shouldRecordErrorAndRethrow() {
    MeteredModelClient client = new MeteredModelClient(new FakeClient("m2", 5, true), meters);

    assertThatThrownBy(() -> client.call("x")).isInstanceOf(ModelUnavailableException.class);

    assertThat(meters.get("llm.errors").tag("model", "m2").counter().count()).isEqualTo(1.0);
    assertThat(meters.get("llm.call.duration").tag("model", "m2").tag("outcome", "error")
            .timer().count()).isEqualTo(1);
  }

  @Test
  void shouldKeepTheNameOfTheWrappedClient() {
    assertThat(new MeteredModelClient(new FakeClient("m3", 1, false), meters).name())
            .isEqualTo("m3");
  }
}