package com.cauerast.gateway_service.service;

import com.cauerast.gateway_service.domain.ModelResult;
import com.cauerast.gateway_service.messaging.EventPublisher;
import com.cauerast.gateway_service.messaging.ExecutionEvent;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class ExecutionOrchestrator {

  private final ExecutionService service;
  private final EventPublisher publisher;

  public ExecutionOrchestrator(ExecutionService service, EventPublisher publisher) {
    this.service = service;
    this.publisher = publisher;
  }

  public List<ModelResult> execute(String prompt, Collection<String> models,
                                   UUID benchmarkId, UUID taskId) {
    List<ModelResult> results = service.execute(prompt, models);

    if (benchmarkId != null && taskId != null) {
      results.forEach(r -> publisher.publish(ExecutionEvent.from(benchmarkId, taskId, r)));
    }
    return results;
  }
}