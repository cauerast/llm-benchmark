package com.cauerast.api_service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tasks")
public class Task {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, length = 50)
  private String category;

  @Column(nullable = false, columnDefinition = "text")
  private String prompt;

  @Column(columnDefinition = "text")
  private String criteria;

  @Enumerated(EnumType.STRING)
  @Column(name = "evaluation_type", nullable = false, length = 20)
  private EvaluationType evaluationType = EvaluationType.JUDGE;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Task() {
    // required by JPA
  }

  public Task(String category, String prompt, String criteria, EvaluationType evaluationType) {
    this.category = category;
    this.prompt = prompt;
    this.criteria = criteria;
    this.evaluationType = orDefault(evaluationType);
  }

  public void update(String category, String prompt, String criteria, EvaluationType evaluationType) {
    this.category = category;
    this.prompt = prompt;
    this.criteria = criteria;
    this.evaluationType = orDefault(evaluationType);
  }

  private static EvaluationType orDefault(EvaluationType type) {
    return type == null ? EvaluationType.JUDGE : type;
  }

  public UUID getId() { return id; }
  public String getCategory() { return category; }
  public String getPrompt() { return prompt; }
  public String getCriteria() { return criteria; }
  public EvaluationType getEvaluationType() { return evaluationType; }
  public Instant getCreatedAt() { return createdAt; }
}