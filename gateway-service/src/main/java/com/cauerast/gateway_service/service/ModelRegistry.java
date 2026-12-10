package com.cauerast.gateway_service.service;

import com.cauerast.gateway_service.exception.ModelNotFoundException;
import com.cauerast.gateway_service.port.ModelClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModelRegistry {

  private final Map<String, ModelClient> clients = new LinkedHashMap<>();

  public ModelRegistry(List<ModelClient> list) {
    list.forEach(c -> clients.put(c.name(), c));
  }

  public ModelClient find(String name) {
    ModelClient client = clients.get(name);
    if (client == null) {
      throw new ModelNotFoundException(name);
    }
    return client;
  }

  public List<String> names() {
    return List.copyOf(clients.keySet());
  }
}