package com.cauerast.gateway_service.messaging;

public interface EventPublisher {

  void publish(ExecutionEvent event);
}