package com.cauerast.gateway_service.adapter;

import java.util.List;

record OllamaChatRequest(
        String model,
        boolean stream,
        List<Message> messages
) {
  record Message(String role, String content) {}
}