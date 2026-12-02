package com.cauerast.api_service.controller;

import com.cauerast.api_service.dto.BenchmarkRequest;
import com.cauerast.api_service.dto.BenchmarkResponse;
import com.cauerast.api_service.service.BenchmarkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/benchmarks")
public class BenchmarkController {

  private final BenchmarkService service;

  public BenchmarkController(BenchmarkService service) {
    this.service = service;
  }

  @GetMapping
  public List<BenchmarkResponse> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  public BenchmarkResponse find(@PathVariable UUID id) {
    return service.find(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public BenchmarkResponse create(@Valid @RequestBody BenchmarkRequest req) {
    return service.create(req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    service.delete(id);
  }
}