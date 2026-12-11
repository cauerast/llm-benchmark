package com.cauerast.api_service.evaluation;

import com.cauerast.api_service.domain.EvaluationType;

public interface Evaluator {

  EvaluationType type();

  Score evaluate(EvaluationInput input);
}