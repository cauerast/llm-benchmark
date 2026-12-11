package com.cauerast.api_service.evaluation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JudgeScoreParserTest {

  @Test
  void shouldParseCleanJson() {
    Score score = JudgeScoreParser.parse("{\"score\": 8, \"reason\": \"good answer\"}");

    assertThat(score.value()).isEqualTo(0.8);
    assertThat(score.explanation()).contains("good answer");
  }

  @Test
  void shouldParseJsonInsideMarkdownFence() {
    Score score = JudgeScoreParser.parse("```json\n{\"score\": 10, \"reason\": \"perfect\"}\n```");

    assertThat(score.value()).isEqualTo(1.0);
  }

  @Test
  void shouldParseFreeTextScore() {
    assertThat(JudgeScoreParser.parse("Score: 7/10 because it is mostly right").value())
            .isEqualTo(0.7);
  }

  @Test
  void shouldAcceptDecimals() {
    assertThat(JudgeScoreParser.parse("{\"score\": 7.5}").value()).isEqualTo(0.75);
  }

  @Test
  void shouldClampValuesAboveTheScale() {
    assertThat(JudgeScoreParser.parse("{\"score\": 100}").value()).isEqualTo(1.0);
  }

  @Test
  void shouldFailWhenThereIsNoScore() {
    assertThatThrownBy(() -> JudgeScoreParser.parse("I think the answer is fine."))
            .isInstanceOf(EvaluationException.class);
  }

  @Test
  void shouldFailOnNull() {
    assertThatThrownBy(() -> JudgeScoreParser.parse(null))
            .isInstanceOf(EvaluationException.class);
  }
}