package com.cauerast.api_service.gateway;

import java.util.List;

public record GatewayExecuteResponse(List<GatewayModelResult> results, long totalDurationMs) {
}