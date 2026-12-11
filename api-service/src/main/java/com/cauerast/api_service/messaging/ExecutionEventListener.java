package com.cauerast.api_service.messaging;

import com.cauerast.api_service.service.ExecutionIngestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ExecutionEventListener {

  private static final Logger log = LoggerFactory.getLogger(ExecutionEventListener.class);

  private final ExecutionIngestService ingest;

  public ExecutionEventListener(ExecutionIngestService ingest) {
    this.ingest = ingest;
  }

  @KafkaListener(topics = "${app.kafka.topic}", groupId = "api-service")
  public void onEvent(ExecutionEvent event) {
    try {
      ingest.ingest(event);
    } catch (DataIntegrityViolationException e) {
      log.warn("Duplicate result ignored (event {}): {}",
              event.eventId(), e.getMostSpecificCause().getMessage());
    }
  }
}