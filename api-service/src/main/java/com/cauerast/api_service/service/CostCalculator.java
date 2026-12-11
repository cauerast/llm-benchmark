package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.ModelPrice;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CostCalculator {

  private static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000);

  public BigDecimal calculate(ModelPrice price, int inputTokens, int outputTokens) {
    if (price == null) {
      return BigDecimal.ZERO;
    }
    BigDecimal input = price.getInputPerMillion().multiply(BigDecimal.valueOf(inputTokens));
    BigDecimal output = price.getOutputPerMillion().multiply(BigDecimal.valueOf(outputTokens));
    return input.add(output).divide(MILLION, 8, RoundingMode.HALF_UP);
  }
}