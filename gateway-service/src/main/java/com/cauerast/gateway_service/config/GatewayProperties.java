package com.cauerast.gateway_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(
        int maxConcurrency,
        boolean fakeEnabled,
        Ollama ollama) {

  public record Ollama(String baseUrl, Duration timeout, List<String> models) {
  }
}