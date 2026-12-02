package com.hybridtestgen.service;

import com.hybridtestgen.entity.FeedbackItem;
import com.hybridtestgen.entity.MethodAnalysis;
import com.hybridtestgen.model.BoundaryClueInfo;
import com.hybridtestgen.model.ClassAnalysisInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromptService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String buildInitialPrompt(ClassAnalysisInfo classInfo, List<MethodAnalysis> methodAnalyses) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert Java Unit Test Generator creating comprehensive JUnit 5 tests.\n");
        sb.append("Follow these strict constraints:\n");
        sb.append("1. Write modern JUnit 5 tests using `org.junit.jupiter.api.Test`, `@BeforeEach`, and `org.junit.jupiter.api.Assertions.*`.\n");
        sb.append("2. Output ONLY clean, valid, compiling Java code inside a standard ```java markdown code fence. Do not include extraneous conversational text.\n");
        sb.append("3. Use the exact package and class names provided below. DO NOT invent fictitious APIs or unverified external dependencies.\n");
        sb.append("4. For each method under test, generate tests for:\n");
        sb.append("   - Normal / Happy path execution\n");
        sb.append("   - Exact boundary values extracted from static analysis\n");
        sb.append("   - Edge cases, zero, null, and negative values\n");
        sb.append("   - Thrown exceptions (`assertThrows(...)`)\n");
        sb.append("5. Include assertive checks on return values and state mutations to guarantee killing mutation test variants (PITest).\n\n");

        sb.append("### Target Class Under Test:\n");
        sb.append("Package: ").append(classInfo.getPackageName()).append("\n");
        sb.append("Class: ").append(classInfo.getClassName()).append("\n");
        sb.append("Imports:\n");
        for (String imp : classInfo.getImports()) {
            sb.append("import ").append(imp).append(";\n");
        }
        sb.append("\n");

        sb.append("### Static Analysis Findings (JavaParser AST Extraction):\n");
        for (MethodAnalysis ma : methodAnalyses) {
            sb.append("--- Method: ").append(ma.getMethodName()).append(" ---\n");
            sb.append("Signature: ").append(ma.getSignature()).append("\n");
            sb.append("Return Type: ").append(ma.getReturnType()).append("\n");
            sb.append("Branches Count: ").append(ma.getBranchCount()).append("\n");
            sb.append("Loops Count: ").append(ma.getLoopCount()).append("\n");
            sb.append("Cyclomatic Complexity: ").append(ma.getCyclomaticComplexity()).append("\n");
            if (ma.getExceptionSummary() != null && !ma.getExceptionSummary().isEmpty()) {
                sb.append("Exceptions: ").append(ma.getExceptionSummary()).append("\n");
            }

            // Boundary clues
            if (ma.getBoundaryClues() != null) {
                try {
                    List<BoundaryClueInfo> clues = objectMapper.readValue(ma.getBoundaryClues(), new TypeReference<List<BoundaryClueInfo>>() {});
                    if (!clues.isEmpty()) {
                        sb.append("Extracted Boundary Clues:\n");
                        for (BoundaryClueInfo clue : clues) {
                            sb.append("  * Condition [").append(clue.getExpression()).append("] -> ").append(clue.getSuggestedTestTarget()).append("\n");
                        }
                    }
                } catch (Exception ignored) {}
            }

            sb.append("Source Code:\n```java\n").append(ma.getSourceCode()).append("\n```\n\n");
        }

        sb.append("Now generate a complete JUnit 5 test class named `").append(classInfo.getClassName()).append("Test`.\n");
        return sb.toString();
    }

    public String buildRefinementPrompt(ClassAnalysisInfo classInfo,
                                        List<MethodAnalysis> methodAnalyses,
                                        String previousTestCode,
                                        List<FeedbackItem> feedbackItems,
                                        int iteration) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are refining an existing JUnit 5 test suite based on automated build and mutation analysis feedback.\n");
        sb.append("Current Iteration: ").append(iteration).append("\n\n");
        sb.append("Target Class: ").append(classInfo.getFullQualifiedName()).append("\n");
        sb.append("Output Format: Return the complete updated Java file inside ```java ... ```.\n\n");

        sb.append("### Automated Evaluation Feedback & Gaps To Address:\n");
        for (FeedbackItem item : feedbackItems) {
            sb.append("[").append(item.getCategory()).append("] Target: ").append(item.getTarget()).append("\n");
            sb.append("  Issue: ").append(item.getDescription()).append("\n");
            sb.append("  Required Action: ").append(item.getRefinementAction()).append("\n\n");
        }

        sb.append("### Previous Generated Test Suite:\n```java\n");
        sb.append(previousTestCode);
        sb.append("\n```\n\n");

        sb.append("Generate the improved, fully self-contained `").append(classInfo.getClassName()).append("Test` class incorporating all required fixes, branch executions, and mutant-killing assertions.\n");
        return sb.toString();
    }
}
