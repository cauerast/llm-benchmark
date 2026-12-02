package com.cauerast.api_service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Task() {
    // required by JPA
  }

  public Task(String category, String prompt, String criteria) {
    this.category = category;
    this.prompt = prompt;
    this.criteria = criteria;
  }

  public void update(String category, String prompt, String criteria) {
    this.category = category;
    this.prompt = prompt;
    this.criteria = criteria;
  }

  public UUID getId() { return id; }
  public String getCategory() { return category; }
  public String getPrompt() { return prompt; }
  public String getCriteria() { return criteria; }
  public Instant getCreatedAt() { return createdAt; }
}