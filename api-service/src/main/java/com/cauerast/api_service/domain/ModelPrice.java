package com.cauerast.api_service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "model_prices")
public class ModelPrice {

  @Id
  @Column(length = 100)
  private String model;

  @Column(name = "input_per_million", nullable = false, precision = 12, scale = 6)
  private BigDecimal inputPerMillion;

  @Column(name = "output_per_million", nullable = false, precision = 12, scale = 6)
  private BigDecimal outputPerMillion;

  protected ModelPrice() {
    // required by JPA
  }

  public ModelPrice(String model, BigDecimal inputPerMillion, BigDecimal outputPerMillion) {
    this.model = model;
    this.inputPerMillion = inputPerMillion;
    this.outputPerMillion = outputPerMillion;
  }

  public String getModel() { return model; }
  public BigDecimal getInputPerMillion() { return inputPerMillion; }
  public BigDecimal getOutputPerMillion() { return outputPerMillion; }
}