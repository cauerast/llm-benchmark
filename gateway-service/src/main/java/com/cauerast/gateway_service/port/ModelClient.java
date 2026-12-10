package com.cauerast.gateway_service.port;

import com.cauerast.gateway_service.domain.ModelResponse;

public interface ModelClient {

  String name();

  ModelResponse call(String prompt);
}