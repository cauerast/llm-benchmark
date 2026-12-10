package com.cauerast.api_service.gateway;

import java.util.List;
import java.util.Set;

public interface GatewayClient {

  List<GatewayModelResult> execute(String prompt, Set<String> models);
}