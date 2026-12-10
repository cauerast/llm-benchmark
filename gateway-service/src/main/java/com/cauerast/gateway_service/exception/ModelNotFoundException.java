package com.cauerast.gateway_service.exception;

public class ModelNotFoundException extends RuntimeException {

  public ModelNotFoundException(String name) {
    super("Model not registered: " + name);
  }
}