package com.cauerast.api_service.evaluation;

public record Score(double value, String explanation) {

  public Score {
    value = Math.max(0.0, Math.min(1.0, value));
  }
}