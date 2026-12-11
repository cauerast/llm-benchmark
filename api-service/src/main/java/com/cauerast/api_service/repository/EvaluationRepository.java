package com.cauerast.api_service.repository;

import com.cauerast.api_service.domain.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EvaluationRepository extends JpaRepository<Evaluation, UUID> {

  List<Evaluation> findByExecutionIdIn(Collection<UUID> executionIds);

  @Query("""
            select ev.executionId
            from Evaluation ev
            join Execution e on e.id = ev.executionId
            where e.benchmarkId = :benchmarkId
            """)
  List<UUID> findEvaluatedExecutionIds(@Param("benchmarkId") UUID benchmarkId);
}