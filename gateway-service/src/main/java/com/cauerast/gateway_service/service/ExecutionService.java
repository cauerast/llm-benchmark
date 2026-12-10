package com.cauerast.gateway_service.service;

import com.cauerast.gateway_service.domain.ModelResponse;
import com.cauerast.gateway_service.domain.ModelResult;
import com.cauerast.gateway_service.exception.ModelUnavailableException;
import com.cauerast.gateway_service.port.ModelClient;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

public class ExecutionService {

  private final ModelRegistry registry;
  private final ExecutorService executor;
  private final Semaphore limit;

  public ExecutionService(ModelRegistry registry, ExecutorService executor, int maxConcurrency) {
    this.registry = registry;
    this.executor = executor;
    this.limit = new Semaphore(maxConcurrency);
  }

  public List<ModelResult> execute(String prompt, Collection<String> modelNames) {
    // validate all names first: an unknown model fails fast, before any call starts
    List<ModelClient> clients = modelNames.stream().map(registry::find).toList();

    List<Future<ModelResult>> futures = clients.stream()
            .map(client -> executor.submit(() -> callOne(client, prompt)))
            .toList();

    return futures.stream().map(ExecutionService::await).toList();
  }

  private ModelResult callOne(ModelClient client, String prompt) throws InterruptedException {
    limit.acquire();
    long start = System.nanoTime();
    try {
      ModelResponse response = client.call(prompt);
      return ModelResult.success(client.name(), response);
    } catch (ModelUnavailableException e) {
      return ModelResult.failure(client.name(), e.getMessage(), millisSince(start));
    } finally {
      limit.release();
    }
  }

  private static ModelResult await(Future<ModelResult> future) {
    try {
      return future.get();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Execution interrupted", e);
    } catch (ExecutionException e) {
      throw new IllegalStateException("Unexpected error during execution", e.getCause());
    }
  }

  private static long millisSince(long startNanos) {
    return (System.nanoTime() - startNanos) / 1_000_000;
  }
}