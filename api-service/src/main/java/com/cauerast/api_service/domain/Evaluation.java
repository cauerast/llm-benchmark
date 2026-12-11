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
@Table(name = "evaluations")
public class Evaluation {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "execution_id", nullable = false, unique = true)
  private UUID executionId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private EvaluationType method;

  @Column(nullable = false)
  private double score;

  @Column(columnDefinition = "text")
  private String explanation;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Evaluation() {
    // required by JPA
  }

  public Evaluation(UUID executionId, EvaluationType method, double score, String explanation) {
    this.executionId = executionId;
    this.method = method;
    this.score = score;
    this.explanation = explanation;
  }

  public UUID getId() { return id; }
  public UUID getExecutionId() { return executionId; }
  public EvaluationType getMethod() { return method; }
  public double getScore() { return score; }
  public String getExplanation() { return explanation; }
  public Instant getCreatedAt() { return createdAt; }
}