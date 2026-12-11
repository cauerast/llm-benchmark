package com.cauerast.api_service.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@EnableConfigurationProperties(EvaluationProperties.class)
public class RunnerConfig {

  @Bean
  ExecutorService runnerExecutor() {
    return Executors.newVirtualThreadPerTaskExecutor();
  }
}