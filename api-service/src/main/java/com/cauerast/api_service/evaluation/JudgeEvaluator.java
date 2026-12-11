package com.cauerast.api_service.evaluation;

import com.cauerast.api_service.config.EvaluationProperties;
import com.cauerast.api_service.domain.EvaluationType;
import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayException;
import com.cauerast.api_service.gateway.GatewayModelResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class JudgeEvaluator implements Evaluator {

  private static final String PROMPT_TEMPLATE = """
            You are a strict grader. Compare the ANSWER with the REFERENCE for the QUESTION.
            Give an integer score from 0 (completely wrong) to 10 (fully correct and clear).
            Reply with ONLY this JSON and nothing else: {"score": <integer 0-10>, "reason": "<one short sentence>"}

            QUESTION:
            %s

            REFERENCE / RUBRIC:
            %s

            ANSWER:
            %s
            """;

  private final GatewayClient gateway;
  private final EvaluationProperties properties;

  public JudgeEvaluator(GatewayClient gateway, EvaluationProperties properties) {
    this.gateway = gateway;
    this.properties = properties;
  }

  @Override
  public EvaluationType type() {
    return EvaluationType.JUDGE;
  }

  @Override
  public Score evaluate(EvaluationInput input) {
    String prompt = PROMPT_TEMPLATE.formatted(input.prompt(), input.criteria(), input.response());

    List<GatewayModelResult> results;
    try {
      results = gateway.execute(prompt, Set.of(properties.judgeModel()));
    } catch (GatewayException e) {
      throw new EvaluationException("Judge unavailable: " + e.getMessage());
    }

    GatewayModelResult result = results.isEmpty() ? null : results.get(0);
    if (result == null || !result.success()) {
      String reason = result == null ? "no result" : result.error();
      throw new EvaluationException("Judge model failed: " + reason);
    }
    return JudgeScoreParser.parse(result.text());
  }
}