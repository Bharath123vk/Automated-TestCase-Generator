package com.hybridtestgen.repository;

import com.hybridtestgen.entity.GenerationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GenerationRunRepository extends JpaRepository<GenerationRun, Long> {
    List<GenerationRun> findByProjectIdOrderByIterationAsc(Long projectId);
    Optional<GenerationRun> findFirstByProjectIdOrderByIterationDesc(Long projectId);
}
