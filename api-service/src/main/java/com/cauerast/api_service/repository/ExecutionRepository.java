package com.cauerast.api_service.repository;

import com.cauerast.api_service.domain.Execution;
import com.cauerast.api_service.dto.ModelSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ExecutionRepository extends JpaRepository<Execution, UUID> {

  List<Execution> findByBenchmarkIdOrderByCreatedAtAsc(UUID benchmarkId);

  List<Execution> findByBenchmarkIdAndSuccessTrue(UUID benchmarkId);

  boolean existsByEventId(UUID eventId);

  long countByBenchmarkId(UUID benchmarkId);

  @Query("""
            select new com.cauerast.api_service.dto.ModelSummary(
                e.model,
                count(e),
                sum(case when e.success = true then 1 else 0 end),
                avg(e.latencyMs),
                sum(e.inputTokens),
                sum(e.outputTokens),
                sum(e.costUsd),
                count(ev),
                avg(ev.score))
            from Execution e
            left join Evaluation ev on ev.executionId = e.id
            where e.benchmarkId = :benchmarkId
            group by e.model
            order by e.model
            """)
  List<ModelSummary> summarize(@Param("benchmarkId") UUID benchmarkId);
}