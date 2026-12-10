package com.cauerast.gateway_service.controller;

import com.cauerast.gateway_service.domain.ModelResult;
import com.cauerast.gateway_service.service.ExecutionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/execute")
public class ExecutionController {

  private final ExecutionService service;

  public ExecutionController(ExecutionService service) {
    this.service = service;
  }

  @PostMapping
  public ExecuteResponse execute(@Valid @RequestBody ExecuteRequest req) {
    long start = System.nanoTime();
    List<ModelResult> results = service.execute(req.prompt(), req.models());
    long durationMs = (System.nanoTime() - start) / 1_000_000;
    return new ExecuteResponse(results, durationMs);
  }
}