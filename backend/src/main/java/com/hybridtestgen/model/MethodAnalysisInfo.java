package com.hybridtestgen.model;

import java.util.ArrayList;
import java.util.List;

public class MethodAnalysisInfo {
    private String className;
    private String methodName;
    private String signature;
    private String returnType;
    private List<String> parameters = new ArrayList<>();
    private List<BranchConditionInfo> branches = new ArrayList<>();
    private List<String> loops = new ArrayList<>();
    private List<String> exceptions = new ArrayList<>();
    private List<BoundaryClueInfo> boundaryClues = new ArrayList<>();
    private int cyclomaticComplexity = 1;
    private String sourceCode;

    public MethodAnalysisInfo() {}

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public String getReturnType() { return returnType; }
    public void setReturnType(String returnType) { this.returnType = returnType; }

    public List<String> getParameters() { return parameters; }
    public void setParameters(List<String> parameters) { this.parameters = parameters; }

    public List<BranchConditionInfo> getBranches() { return branches; }
    public void setBranches(List<BranchConditionInfo> branches) { this.branches = branches; }

    public List<String> getLoops() { return loops; }
    public void setLoops(List<String> loops) { this.loops = loops; }

    public List<String> getExceptions() { return exceptions; }
    public void setExceptions(List<String> exceptions) { this.exceptions = exceptions; }

    public List<BoundaryClueInfo> getBoundaryClues() { return boundaryClues; }
    public void setBoundaryClues(List<BoundaryClueInfo> boundaryClues) { this.boundaryClues = boundaryClues; }

    public int getCyclomaticComplexity() { return cyclomaticComplexity; }
    public void setCyclomaticComplexity(int cyclomaticComplexity) { this.cyclomaticComplexity = cyclomaticComplexity; }

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
}
