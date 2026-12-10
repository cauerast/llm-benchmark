package com.cauerast.api_service.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(String baseUrl, Duration timeout) {
}