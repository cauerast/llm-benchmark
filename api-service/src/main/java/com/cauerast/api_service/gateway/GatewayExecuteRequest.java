package com.cauerast.api_service.gateway;

import java.util.Set;
import java.util.UUID;

public record GatewayExecuteRequest(UUID benchmarkId, UUID taskId, String prompt, Set<String> models) {
}