package com.cauerast.gateway_service.messaging;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ExecutionEventContractTest {

  private final JsonMapper mapper = JsonMapper.builder().build();

  private InputStream fixture() {
    return getClass().getResourceAsStream("/contracts/execution-event.json");
  }

  @Test
  void shouldReadTheAgreedMessage() throws Exception {
    ExecutionEvent event = mapper.readValue(fixture(), ExecutionEvent.class);

    assertThat(event.eventId()).isEqualTo(UUID.fromString("7d7a0d3e-3b1f-4f0e-9c52-2f6d1f0b9a11"));
    assertThat(event.model()).isEqualTo("fake-fast");
    assertThat(event.success()).isTrue();
    assertThat(event.text()).isEqualTo("Paris.");
    assertThat(event.inputTokens()).isEqualTo(12);
    assertThat(event.outputTokens()).isEqualTo(3);
    assertThat(event.latencyMs()).isEqualTo(215);
    assertThat(event.error()).isNull();
    assertThat(event.occurredAt()).isEqualTo(Instant.parse("2026-01-15T10:30:00Z"));
  }

  @Test
  void shouldWriteExactlyTheAgreedFields() throws Exception {
    ExecutionEvent event = mapper.readValue(fixture(), ExecutionEvent.class);

    JsonNode written = mapper.readTree(mapper.writeValueAsString(event));
    JsonNode expected = mapper.readTree(fixture());

    assertThat(written).isEqualTo(expected);
  }
}