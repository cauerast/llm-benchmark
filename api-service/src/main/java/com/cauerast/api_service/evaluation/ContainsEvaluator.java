package com.cauerast.api_service.evaluation;

import com.cauerast.api_service.domain.EvaluationType;
import org.springframework.stereotype.Component;

@Component
public class ContainsEvaluator implements Evaluator {

  @Override
  public EvaluationType type() {
    return EvaluationType.CONTAINS;
  }

  @Override
  public Score evaluate(EvaluationInput input) {
    String reference = Texts.normalize(input.criteria());
    boolean match = !reference.isEmpty() && Texts.normalize(input.response()).contains(reference);
    return new Score(match ? 1.0 : 0.0,
            match ? "Answer contains the reference" : "Answer does not contain the reference");
  }
}