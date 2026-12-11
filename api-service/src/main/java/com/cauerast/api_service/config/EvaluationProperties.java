package com.cauerast.api_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "evaluation")
public record EvaluationProperties(String judgeModel) {
}