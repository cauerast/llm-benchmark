package com.cauerast.api_service.evaluation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SimpleEvaluatorsTest {

  private final ExactEvaluator exact = new ExactEvaluator();
  private final ContainsEvaluator contains = new ContainsEvaluator();

  private EvaluationInput input(String criteria, String response) {
    return new EvaluationInput("question", criteria, response);
  }

  @Test
  void exactShouldIgnoreCaseSpacesAndFinalPunctuation() {
    assertThat(exact.evaluate(input("Paris", "  paris. ")).value()).isEqualTo(1.0);
    assertThat(exact.evaluate(input("4", "4")).value()).isEqualTo(1.0);
  }

  @Test
  void exactShouldRejectDifferentText() {
    assertThat(exact.evaluate(input("Paris", "The capital is Paris")).value()).isEqualTo(0.0);
    assertThat(exact.evaluate(input("4", "5")).value()).isEqualTo(0.0);
  }

  @Test
  void containsShouldFindReferenceInsideLongerAnswer() {
    assertThat(contains.evaluate(input("Paris", "The capital of France is Paris.")).value())
            .isEqualTo(1.0);
  }

  @Test
  void containsShouldRejectWhenReferenceIsMissing() {
    assertThat(contains.evaluate(input("Paris", "I do not know")).value()).isEqualTo(0.0);
  }

  @Test
  void containsShouldNotMatchEverythingWhenReferenceIsBlank() {
    assertThat(contains.evaluate(input("   ", "anything")).value()).isEqualTo(0.0);
  }

  @Test
  void shouldHandleNullResponse() {
    assertThat(exact.evaluate(input("Paris", null)).value()).isEqualTo(0.0);
    assertThat(contains.evaluate(input("Paris", null)).value()).isEqualTo(0.0);
  }
}