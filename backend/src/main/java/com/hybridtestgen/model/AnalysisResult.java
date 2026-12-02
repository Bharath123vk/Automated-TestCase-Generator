package com.hybridtestgen.model;

import java.util.ArrayList;
import java.util.List;

public class AnalysisResult {
    private Long projectId;
    private int totalClasses;
    private int totalMethods;
    private int totalBranches;
    private int totalBoundaryClues;
    private List<ClassAnalysisInfo> classes = new ArrayList<>();

    public AnalysisResult() {}

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public int getTotalClasses() { return totalClasses; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }

    public int getTotalMethods() { return totalMethods; }
    public void setTotalMethods(int totalMethods) { this.totalMethods = totalMethods; }

    public int getTotalBranches() { return totalBranches; }
    public void setTotalBranches(int totalBranches) { this.totalBranches = totalBranches; }

    public int getTotalBoundaryClues() { return totalBoundaryClues; }
    public void setTotalBoundaryClues(int totalBoundaryClues) { this.totalBoundaryClues = totalBoundaryClues; }

    public List<ClassAnalysisInfo> getClasses() { return classes; }
    public void setClasses(List<ClassAnalysisInfo> classes) { this.classes = classes; }
}
