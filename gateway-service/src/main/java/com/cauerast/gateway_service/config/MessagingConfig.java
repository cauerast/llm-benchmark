package com.cauerast.gateway_service.config;

import com.cauerast.gateway_service.messaging.EventPublisher;
import com.cauerast.gateway_service.messaging.ExecutionEvent;
import com.cauerast.gateway_service.messaging.KafkaEventPublisher;
import com.cauerast.gateway_service.service.ExecutionOrchestrator;
import com.cauerast.gateway_service.service.ExecutionService;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class MessagingConfig {

  @Bean
  NewTopic executionsTopic(@Value("${app.kafka.topic}") String topic) {
    return TopicBuilder.name(topic).partitions(3).replicas(1).build();
  }

  @Bean
  EventPublisher eventPublisher(KafkaTemplate<String, ExecutionEvent> kafka,
                                @Value("${app.kafka.topic}") String topic) {
    return new KafkaEventPublisher(kafka, topic);
  }

  @Bean
  ExecutionOrchestrator executionOrchestrator(ExecutionService service, EventPublisher publisher) {
    return new ExecutionOrchestrator(service, publisher);
  }
}