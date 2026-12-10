package com.cauerast.api_service.gateway;

public class GatewayException extends RuntimeException {

  public GatewayException(String message, Throwable cause) {
    super(message, cause);
  }
}