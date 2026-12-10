package com.cauerast.api_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class RunnerConfig {

  @Bean
  ExecutorService runnerExecutor() {
    return Executors.newVirtualThreadPerTaskExecutor();
  }
}