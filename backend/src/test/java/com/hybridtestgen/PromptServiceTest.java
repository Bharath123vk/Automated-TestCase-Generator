package com.hybridtestgen;

import com.hybridtestgen.entity.MethodAnalysis;
import com.hybridtestgen.model.ClassAnalysisInfo;
import com.hybridtestgen.service.PromptService;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PromptServiceTest {

    @Test
    void testBuildInitialPrompt() {
        PromptService promptService = new PromptService();
        ClassAnalysisInfo cInfo = new ClassAnalysisInfo();
        cInfo.setPackageName("com.example.banking");
        cInfo.setClassName("AccountService");
        cInfo.setImports(List.of("java.util.List"));

        MethodAnalysis ma = new MethodAnalysis();
        ma.setMethodName("deposit");
        ma.setSignature("public double deposit(double amount)");
        ma.setReturnType("double");
        ma.setBranchCount(2);
        ma.setLoopCount(0);
        ma.setCyclomaticComplexity(3);
        ma.setSourceCode("public double deposit(double amount) { ... }");

        String prompt = promptService.buildInitialPrompt(cInfo, List.of(ma));
        assertNotNull(prompt);
        assertTrue(prompt.contains("AccountService"));
        assertTrue(prompt.contains("deposit"));
        assertTrue(prompt.contains("JUnit 5"));
        assertTrue(prompt.contains("Extracted Boundary Clues") || prompt.contains("Cyclomatic Complexity: 3"));
    }
}
