package com.hybridtestgen.repository;

import com.hybridtestgen.entity.FeedbackItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackItemRepository extends JpaRepository<FeedbackItem, Long> {
    List<FeedbackItem> findByEvaluationRunId(Long evaluationRunId);
    List<FeedbackItem> findByEvaluationRunIdIn(List<Long> evaluationRunIds);
}
