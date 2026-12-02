package com.hybridtestgen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "method_analysis")
public class MethodAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "analysis_run_id", nullable = false)
    private Long analysisRunId;

    @Column(name = "class_name", nullable = false)
    private String className;

    @Column(name = "method_name", nullable = false)
    private String methodName;

    @Column(name = "signature", length = 1024)
    private String signature;

    @Column(name = "return_type")
    private String returnType;

    @Column(name = "branch_count")
    private Integer branchCount = 0;

    @Column(name = "loop_count")
    private Integer loopCount = 0;

    @Column(name = "cyclomatic_complexity")
    private Integer cyclomaticComplexity = 1;

    @Column(name = "exception_summary", columnDefinition = "TEXT")
    private String exceptionSummary;

    @Column(name = "boundary_clues", columnDefinition = "TEXT")
    private String boundaryClues;

    @Column(name = "parameters_json", columnDefinition = "TEXT")
    private String parametersJson;

    @Column(name = "source_code", columnDefinition = "TEXT")
    private String sourceCode;

    public MethodAnalysis() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAnalysisRunId() { return analysisRunId; }
    public void setAnalysisRunId(Long analysisRunId) { this.analysisRunId = analysisRunId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public String getReturnType() { return returnType; }
    public void setReturnType(String returnType) { this.returnType = returnType; }

    public Integer getBranchCount() { return branchCount; }
    public void setBranchCount(Integer branchCount) { this.branchCount = branchCount; }

    public Integer getLoopCount() { return loopCount; }
    public void setLoopCount(Integer loopCount) { this.loopCount = loopCount; }

    public Integer getCyclomaticComplexity() { return cyclomaticComplexity; }
    public void setCyclomaticComplexity(Integer cyclomaticComplexity) { this.cyclomaticComplexity = cyclomaticComplexity; }

    public String getExceptionSummary() { return exceptionSummary; }
    public void setExceptionSummary(String exceptionSummary) { this.exceptionSummary = exceptionSummary; }

    public String getBoundaryClues() { return boundaryClues; }
    public void setBoundaryClues(String boundaryClues) { this.boundaryClues = boundaryClues; }

    public String getParametersJson() { return parametersJson; }
    public void setParametersJson(String parametersJson) { this.parametersJson = parametersJson; }

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
}
