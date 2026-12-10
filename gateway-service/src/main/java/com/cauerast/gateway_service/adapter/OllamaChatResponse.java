package com.cauerast.gateway_service.adapter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
record OllamaChatResponse(
        Message message,
        @JsonProperty("prompt_eval_count") Integer promptEvalCount,
        @JsonProperty("eval_count") Integer evalCount) {

  @JsonIgnoreProperties(ignoreUnknown = true)
  record Message(String role, String content) {
  }
}