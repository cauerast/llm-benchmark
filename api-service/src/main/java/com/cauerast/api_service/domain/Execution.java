package com.cauerast.api_service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "executions")
public class Execution {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "event_id")
  private UUID eventId;

  @Column(name = "benchmark_id", nullable = false)
  private UUID benchmarkId;

  @Column(name = "task_id", nullable = false)
  private UUID taskId;

  @Column(nullable = false, length = 100)
  private String model;

  @Column(nullable = false)
  private boolean success;

  @Column(name = "response_text", columnDefinition = "text")
  private String responseText;

  @Column(name = "input_tokens", nullable = false)
  private int inputTokens;

  @Column(name = "output_tokens", nullable = false)
  private int outputTokens;

  @Column(name = "latency_ms", nullable = false)
  private long latencyMs;

  @Column(name = "cost_usd", nullable = false, precision = 14, scale = 8)
  private BigDecimal costUsd = BigDecimal.ZERO;

  @Column(columnDefinition = "text")
  private String error;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Execution() {
    // required by JPA
  }

  public Execution(UUID eventId, UUID benchmarkId, UUID taskId, String model, boolean success,
                   String responseText, int inputTokens, int outputTokens, long latencyMs,
                   String error, BigDecimal costUsd) {
    this.eventId = eventId;
    this.benchmarkId = benchmarkId;
    this.taskId = taskId;
    this.model = model;
    this.success = success;
    this.responseText = responseText;
    this.inputTokens = inputTokens;
    this.outputTokens = outputTokens;
    this.latencyMs = latencyMs;
    this.error = error;
    this.costUsd = costUsd;
  }

  public UUID getId() { return id; }
  public UUID getEventId() { return eventId; }
  public UUID getBenchmarkId() { return benchmarkId; }
  public UUID getTaskId() { return taskId; }
  public String getModel() { return model; }
  public boolean isSuccess() { return success; }
  public String getResponseText() { return responseText; }
  public int getInputTokens() { return inputTokens; }
  public int getOutputTokens() { return outputTokens; }
  public long getLatencyMs() { return latencyMs; }
  public BigDecimal getCostUsd() { return costUsd; }
  public String getError() { return error; }
  public Instant getCreatedAt() { return createdAt; }
}