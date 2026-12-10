package com.cauerast.gateway_service.controller;

import com.cauerast.gateway_service.domain.ModelResult;

import java.util.List;

public record ExecuteResponse(List<ModelResult> results, long totalDurationMs) {
}