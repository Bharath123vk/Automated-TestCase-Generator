package com.hybridtestgen.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "analysis_runs")
public class AnalysisRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "run_number")
    private Integer runNumber = 1;

    @Column(name = "analysis_summary", columnDefinition = "TEXT")
    private String analysisSummary;

    @Column(name = "total_classes")
    private Integer totalClasses = 0;

    @Column(name = "total_methods")
    private Integer totalMethods = 0;

    @Column(name = "total_branches")
    private Integer totalBranches = 0;

    @Column(name = "total_boundary_clues")
    private Integer totalBoundaryClues = 0;

    @Column(name = "analyzed_at")
    private LocalDateTime analyzedAt;

    public AnalysisRun() {
        this.analyzedAt = LocalDateTime.now();
    }

    public AnalysisRun(Long projectId, Integer runNumber, String analysisSummary) {
        this();
        this.projectId = projectId;
        this.runNumber = runNumber;
        this.analysisSummary = analysisSummary;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Integer getRunNumber() { return runNumber; }
    public void setRunNumber(Integer runNumber) { this.runNumber = runNumber; }

    public String getAnalysisSummary() { return analysisSummary; }
    public void setAnalysisSummary(String analysisSummary) { this.analysisSummary = analysisSummary; }

    public Integer getTotalClasses() { return totalClasses; }
    public void setTotalClasses(Integer totalClasses) { this.totalClasses = totalClasses; }

    public Integer getTotalMethods() { return totalMethods; }
    public void setTotalMethods(Integer totalMethods) { this.totalMethods = totalMethods; }

    public Integer getTotalBranches() { return totalBranches; }
    public void setTotalBranches(Integer totalBranches) { this.totalBranches = totalBranches; }

    public Integer getTotalBoundaryClues() { return totalBoundaryClues; }
    public void setTotalBoundaryClues(Integer totalBoundaryClues) { this.totalBoundaryClues = totalBoundaryClues; }

    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
}
