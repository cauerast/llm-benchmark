package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.ModelPrice;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CostCalculatorTest {

  private final CostCalculator calculator = new CostCalculator();

  @Test
  void shouldCalculateInputAndOutputCost() {
    ModelPrice price = new ModelPrice("m", new BigDecimal("0.10"), new BigDecimal("0.40"));

    BigDecimal cost = calculator.calculate(price, 1_000_000, 500_000);

    assertThat(cost).isEqualByComparingTo("0.30");
  }

  @Test
  void shouldHandleSmallTokenCountsWithoutLosingPrecision() {
    ModelPrice price = new ModelPrice("m", new BigDecimal("1.00"), new BigDecimal("3.00"));

    BigDecimal cost = calculator.calculate(price, 1000, 0);

    assertThat(cost).isEqualByComparingTo("0.001");
  }

  @Test
  void shouldBeZeroForFreeLocalModels() {
    ModelPrice price = new ModelPrice("llama", BigDecimal.ZERO, BigDecimal.ZERO);

    assertThat(calculator.calculate(price, 500, 500)).isEqualByComparingTo("0");
  }

  @Test
  void shouldBeZeroWhenThereIsNoPrice() {
    assertThat(calculator.calculate(null, 500, 500)).isEqualByComparingTo("0");
  }
}