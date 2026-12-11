package com.cauerast.gateway_service.messaging;

import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class KafkaEventPublisher implements EventPublisher {

  private final KafkaTemplate<String, ExecutionEvent> kafka;
  private final String topic;

  public KafkaEventPublisher(KafkaTemplate<String, ExecutionEvent> kafka, String topic) {
    this.kafka = kafka;
    this.topic = topic;
  }

  @Override
  public void publish(ExecutionEvent event) {
    try {
      kafka.send(topic, event.benchmarkId().toString(), event).get(10, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new EventPublishException("Interrupted while publishing event " + event.eventId(), e);
    } catch (ExecutionException | TimeoutException e) {
      throw new EventPublishException("Could not publish event " + event.eventId(), e);
    }
  }
}