package com.cauerast.api_service.gateway;

import java.util.Set;

public record GatewayExecuteRequest(String prompt, Set<String> models) {
}