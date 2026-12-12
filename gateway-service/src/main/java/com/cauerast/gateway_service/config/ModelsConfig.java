package com.cauerast.gateway_service.config;

import com.cauerast.gateway_service.adapter.FakeClient;
import com.cauerast.gateway_service.adapter.MeteredModelClient;
import com.cauerast.gateway_service.adapter.OllamaClient;
import com.cauerast.gateway_service.port.ModelClient;
import com.cauerast.gateway_service.service.ExecutionService;
import com.cauerast.gateway_service.service.ModelRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@EnableConfigurationProperties(GatewayProperties.class)
public class ModelsConfig {

  @Bean
  ExecutorService virtualExecutor() {
    return Executors.newVirtualThreadPerTaskExecutor();
  }

  @Bean
  RestClient ollamaRestClient(GatewayProperties props) {
    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1) // Ollama speaks HTTP/1.1 only
                    .build());
    factory.setReadTimeout(props.ollama().timeout());
    return RestClient.builder()
            .baseUrl(props.ollama().baseUrl())
            .requestFactory(factory)
            .build();
  }

  @Bean
  ModelRegistry modelRegistry(GatewayProperties props, RestClient ollamaRestClient,
                              MeterRegistry meters) {
    List<ModelClient> clients = new ArrayList<>();

    props.ollama().models().forEach(name ->
            clients.add(new MeteredModelClient(new OllamaClient(ollamaRestClient, name), meters)));

    if (props.fakeEnabled()) {
      clients.add(new MeteredModelClient(new FakeClient("fake-fast", 200, false), meters));
      clients.add(new MeteredModelClient(new FakeClient("fake-slow", 1500, false), meters));
      clients.add(new MeteredModelClient(new FakeClient("fake-unstable", 300, true), meters));
    }
    return new ModelRegistry(clients);
  }

  @Bean
  ExecutionService executionService(ModelRegistry registry, ExecutorService executor,
                                    GatewayProperties props) {
    return new ExecutionService(registry, executor, props.maxConcurrency());
  }
}