package com.hybridtestgen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "test_artifacts")
public class TestArtifact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generation_run_id", nullable = false)
    private Long generationRunId;

    @Column(name = "file_path", length = 1024)
    private String filePath;

    @Column(name = "class_name", nullable = false)
    private String className;

    @Column(name = "test_code", columnDefinition = "TEXT")
    private String testCode;

    @Column(length = 128)
    private String checksum;

    @Column(name = "compile_status")
    private String compileStatus; // SUCCESS, FAILED

    @Column(name = "execution_status")
    private String executionStatus; // PASSED, FAILED, SKIPPED

    @Column(name = "error_output", columnDefinition = "TEXT")
    private String errorOutput;

    public TestArtifact() {}

    public TestArtifact(Long generationRunId, String filePath, String className, String testCode) {
        this.generationRunId = generationRunId;
        this.filePath = filePath;
        this.className = className;
        this.testCode = testCode;
        this.compileStatus = "PENDING";
        this.executionStatus = "PENDING";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGenerationRunId() { return generationRunId; }
    public void setGenerationRunId(Long generationRunId) { this.generationRunId = generationRunId; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getTestCode() { return testCode; }
    public void setTestCode(String testCode) { this.testCode = testCode; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }

    public String getCompileStatus() { return compileStatus; }
    public void setCompileStatus(String compileStatus) { this.compileStatus = compileStatus; }

    public String getExecutionStatus() { return executionStatus; }
    public void setExecutionStatus(String executionStatus) { this.executionStatus = executionStatus; }

    public String getErrorOutput() { return errorOutput; }
    public void setErrorOutput(String errorOutput) { this.errorOutput = errorOutput; }
}
