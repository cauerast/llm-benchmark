package com.cauerast.api_service.evaluation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class JudgeScoreParser {

  private static final Pattern SCORE = Pattern.compile("(?i)score\\W{0,5}(\\d+(?:\\.\\d+)?)");
  private static final int MAX_EXPLANATION = 500;

  private JudgeScoreParser() {
  }

  static Score parse(String judgeOutput) {
    if (judgeOutput == null) {
      throw new EvaluationException("Judge returned no text");
    }
    Matcher matcher = SCORE.matcher(judgeOutput);
    if (!matcher.find()) {
      throw new EvaluationException("Judge output has no score: " + shorten(judgeOutput));
    }
    double raw = Double.parseDouble(matcher.group(1));
    return new Score(raw / 10.0, shorten(judgeOutput.strip()));
  }

  private static String shorten(String text) {
    return text.length() <= MAX_EXPLANATION ? text : text.substring(0, MAX_EXPLANATION);
  }
}