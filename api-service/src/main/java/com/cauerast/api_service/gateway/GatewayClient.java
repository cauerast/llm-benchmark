package com.cauerast.api_service.gateway;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface GatewayClient {

  /** A plain execution: no events are published (used, for example, by a judge model). */
  List<GatewayModelResult> execute(String prompt, Set<String> models);

  /** An execution that belongs to a benchmark task: the gateway publishes events. */
  List<GatewayModelResult> execute(UUID benchmarkId, UUID taskId, String prompt, Set<String> models);
}