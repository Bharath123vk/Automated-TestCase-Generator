package com.hybridtestgen.repository;

import com.hybridtestgen.entity.TestArtifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestArtifactRepository extends JpaRepository<TestArtifact, Long> {
    List<TestArtifact> findByGenerationRunId(Long generationRunId);
}
