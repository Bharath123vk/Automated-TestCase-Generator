package com.hybridtestgen.repository;

import com.hybridtestgen.entity.MethodAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MethodAnalysisRepository extends JpaRepository<MethodAnalysis, Long> {
    List<MethodAnalysis> findByAnalysisRunId(Long analysisRunId);
    List<MethodAnalysis> findByAnalysisRunIdAndClassName(Long analysisRunId, String className);
}
