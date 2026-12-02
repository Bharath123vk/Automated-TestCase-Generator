package com.hybridtestgen.model;

import java.util.ArrayList;
import java.util.List;

public class ExecutionResult {
    private boolean success;
    private int exitCode;
    private int testsRun;
    private int testsPassed;
    private int testsFailed;
    private int testsSkipped;
    private List<String> compilationErrors = new ArrayList<>();
    private List<String> failureDetails = new ArrayList<>();
    private String logs;

    public ExecutionResult() {}

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public int getExitCode() { return exitCode; }
    public void setExitCode(int exitCode) { this.exitCode = exitCode; }

    public int getTestsRun() { return testsRun; }
    public void setTestsRun(int testsRun) { this.testsRun = testsRun; }

    public int getTestsPassed() { return testsPassed; }
    public void setTestsPassed(int testsPassed) { this.testsPassed = testsPassed; }

    public int getTestsFailed() { return testsFailed; }
    public void setTestsFailed(int testsFailed) { this.testsFailed = testsFailed; }

    public int getTestsSkipped() { return testsSkipped; }
    public void setTestsSkipped(int testsSkipped) { this.testsSkipped = testsSkipped; }

    public List<String> getCompilationErrors() { return compilationErrors; }
    public void setCompilationErrors(List<String> compilationErrors) { this.compilationErrors = compilationErrors; }

    public List<String> getFailureDetails() { return failureDetails; }
    public void setFailureDetails(List<String> failureDetails) { this.failureDetails = failureDetails; }

    public String getLogs() { return logs; }
    public void setLogs(String logs) { this.logs = logs; }
}
