package com.cauerast.api_service.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "benchmarks")
public class Benchmark {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, length = 120)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private BenchmarkStatus status = BenchmarkStatus.PENDING;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  @ManyToMany
  @JoinTable(
          name = "benchmark_tasks",
          joinColumns = @JoinColumn(name = "benchmark_id"),
          inverseJoinColumns = @JoinColumn(name = "task_id"))
  private Set<Task> tasks = new HashSet<>();

  @ElementCollection
  @CollectionTable(name = "benchmark_models", joinColumns = @JoinColumn(name = "benchmark_id"))
  @Column(name = "model", nullable = false, length = 100)
  private Set<String> models = new HashSet<>();

  protected Benchmark() {
    // required by JPA
  }

  public Benchmark(String name, Set<Task> tasks, Set<String> models) {
    this.name = name;
    this.tasks = tasks;
    this.models = models;
  }

  public void markRunning() {
    if (status != BenchmarkStatus.PENDING) {
      throw new IllegalStateException("Benchmark is not PENDING: " + status);
    }
    this.status = BenchmarkStatus.RUNNING;
  }

  public void markCompleted() {
    this.status = BenchmarkStatus.COMPLETED;
  }

  public void markFailed() {
    this.status = BenchmarkStatus.FAILED;
  }

  public UUID getId() { return id; }
  public String getName() { return name; }
  public BenchmarkStatus getStatus() { return status; }
  public Instant getCreatedAt() { return createdAt; }
  public Set<Task> getTasks() { return tasks; }
  public Set<String> getModels() { return models; }
}