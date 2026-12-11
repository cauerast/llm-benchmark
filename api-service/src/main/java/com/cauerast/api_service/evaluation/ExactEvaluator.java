package com.cauerast.api_service.evaluation;

import com.cauerast.api_service.domain.EvaluationType;
import org.springframework.stereotype.Component;

@Component
public class ExactEvaluator implements Evaluator {

  @Override
  public EvaluationType type() {
    return EvaluationType.EXACT;
  }

  @Override
  public Score evaluate(EvaluationInput input) {
    boolean match = Texts.normalize(input.response()).equals(Texts.normalize(input.criteria()));
    return new Score(match ? 1.0 : 0.0,
            match ? "Answer equals the reference" : "Answer differs from the reference");
  }
}