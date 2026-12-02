package com.hybridtestgen.service;

import com.hybridtestgen.entity.FeedbackItem;
import com.hybridtestgen.model.CoverageReport;
import com.hybridtestgen.model.ExecutionResult;
import com.hybridtestgen.model.MutantDetail;
import com.hybridtestgen.model.MutationReport;
import com.hybridtestgen.repository.FeedbackItemRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackItemRepository feedbackItemRepository;

    public FeedbackService(FeedbackItemRepository feedbackItemRepository) {
        this.feedbackItemRepository = feedbackItemRepository;
    }

    public List<FeedbackItem> deriveFeedback(Long evaluationRunId,
                                            ExecutionResult executionResult,
                                            CoverageReport coverageReport,
                                            MutationReport mutationReport) {
        List<FeedbackItem> items = new ArrayList<>();

        // 1. Compilation Errors Feedback (Highest Priority)
        if (executionResult != null && !executionResult.getCompilationErrors().isEmpty()) {
            for (String error : executionResult.getCompilationErrors()) {
                FeedbackItem item = new FeedbackItem(
                        evaluationRunId,
                        "COMPILATION_ERROR",
                        "Build & Compilation",
                        error,
                        "Fix compilation failure by aligning with actual method signatures, types, and visible constructor/method access."
                );
                items.add(feedbackItemRepository.save(item));
            }
            return items; // Must fix compilation first
        }

        // 2. Failed Tests Feedback
        if (executionResult != null && executionResult.getTestsFailed() > 0) {
            for (String failure : executionResult.getFailureDetails()) {
                FeedbackItem item = new FeedbackItem(
                        evaluationRunId,
                        "RUNTIME_FAILURE",
                        "Test Execution Failure",
                        failure,
                        "Review expected behavior and adjust assertion or input parameters to match the method's actual logic."
                );
                items.add(feedbackItemRepository.save(item));
            }
        }

        // 3. JaCoCo Uncovered Branches Feedback
        if (coverageReport != null) {
            for (String uncovered : coverageReport.getUncoveredBranchDescriptions()) {
                FeedbackItem item = new FeedbackItem(
                        evaluationRunId,
                        "UNCOVERED_BRANCH",
                        uncovered.split(" has ")[0],
                        uncovered,
                        "Generate test input that exercises the alternative decision path (e.g. false branch, empty collection, or boundary limit)."
                );
                items.add(feedbackItemRepository.save(item));
            }
        }

        // 4. PIT Surviving Mutants Feedback
        if (mutationReport != null) {
            for (MutantDetail mutant : mutationReport.getMutants()) {
                if ("SURVIVED".equalsIgnoreCase(mutant.getStatus())) {
                    String target = mutant.getMutatedClass() + "." + mutant.getMutatedMethod() + "():line " + mutant.getLineNumber();
                    String action = "Strengthen assertions around line " + mutant.getLineNumber() + ". Mutant survived with mutator [" + mutant.getMutator() + "]. Test boundary values directly.";
                    FeedbackItem item = new FeedbackItem(
                            evaluationRunId,
                            "SURVIVING_MUTANT",
                            target,
                            "Mutant [" + mutant.getMutator() + "] at line " + mutant.getLineNumber() + ": " + mutant.getDescription(),
                            action
                    );
                    items.add(feedbackItemRepository.save(item));
                }
            }
        }

        return items;
    }
}
