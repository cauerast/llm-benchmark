package com.cauerast.api_service.evaluation;

import com.cauerast.api_service.config.EvaluationProperties;
import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayException;
import com.cauerast.api_service.gateway.GatewayModelResult;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JudgeEvaluatorTest {

  private final GatewayClient gateway = mock(GatewayClient.class);
  private final JudgeEvaluator judge = new JudgeEvaluator(gateway, new EvaluationProperties("judge-model"));
  private final EvaluationInput input =
          new EvaluationInput("What is a record?", "An immutable data carrier", "It holds data.");

  @Test
  void shouldScoreFromJudgeAnswerAndSendAllPartsInThePrompt() {
    when(gateway.execute(anyString(), any())).thenReturn(List.of(
            new GatewayModelResult("judge-model", true, "{\"score\": 6, \"reason\": \"partial\"}", 10, 10, 50, null)));

    Score score = judge.evaluate(input);

    assertThat(score.value()).isEqualTo(0.6);

    ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
    verify(gateway).execute(prompt.capture(), eq(Set.of("judge-model")));
    assertThat(prompt.getValue())
            .contains("What is a record?")
            .contains("An immutable data carrier")
            .contains("It holds data.");
  }

  @Test
  void shouldFailWhenJudgeModelFails() {
    when(gateway.execute(anyString(), any())).thenReturn(List.of(
            new GatewayModelResult("judge-model", false, null, 0, 0, 5, "timeout")));

    assertThatThrownBy(() -> judge.evaluate(input))
            .isInstanceOf(EvaluationException.class)
            .hasMessageContaining("timeout");
  }

  @Test
  void shouldFailWhenGatewayIsDown() {
    when(gateway.execute(anyString(), any())).thenThrow(new GatewayException("down", null));

    assertThatThrownBy(() -> judge.evaluate(input))
            .isInstanceOf(EvaluationException.class)
            .hasMessageContaining("unavailable");
  }
}