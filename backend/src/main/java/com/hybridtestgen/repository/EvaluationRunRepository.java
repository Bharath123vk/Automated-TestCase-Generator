package com.hybridtestgen.repository;

import com.hybridtestgen.entity.EvaluationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationRunRepository extends JpaRepository<EvaluationRun, Long> {
    Optional<EvaluationRun> findByGenerationRunId(Long generationRunId);
    List<EvaluationRun> findByGenerationRunIdIn(List<Long> generationRunIds);
}
