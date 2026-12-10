package com.cauerast.api_service.config;

import com.cauerast.api_service.gateway.GatewayClient;
import com.cauerast.api_service.gateway.GatewayProperties;
import com.cauerast.api_service.gateway.HttpGatewayClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
@EnableConfigurationProperties(GatewayProperties.class)
public class GatewayConfig {

  @Bean
  RestClient gatewayRestClient(GatewayProperties props) {
    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(HttpClient.newHttpClient());
    factory.setReadTimeout(props.timeout());
    return RestClient.builder()
            .baseUrl(props.baseUrl())
            .requestFactory(factory)
            .build();
  }

  @Bean
  GatewayClient gatewayClient(RestClient gatewayRestClient) {
    return new HttpGatewayClient(gatewayRestClient);
  }
}