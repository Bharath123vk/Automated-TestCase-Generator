package com.hybridtestgen.repository;

import com.hybridtestgen.entity.AnalysisRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisRunRepository extends JpaRepository<AnalysisRun, Long> {
    List<AnalysisRun> findByProjectIdOrderByRunNumberDesc(Long projectId);
    Optional<AnalysisRun> findFirstByProjectIdOrderByRunNumberDesc(Long projectId);
}
