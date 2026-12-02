package com.cauerast.api_service.repository;

import com.cauerast.api_service.domain.Benchmark;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BenchmarkRepository extends JpaRepository<Benchmark, UUID> {

  @Override
  @EntityGraph(attributePaths = {"tasks", "models"})
  Optional<Benchmark> findById(UUID id);

  @EntityGraph(attributePaths = {"tasks", "models"})
  List<Benchmark> findAllByOrderByCreatedAtDesc();
}
