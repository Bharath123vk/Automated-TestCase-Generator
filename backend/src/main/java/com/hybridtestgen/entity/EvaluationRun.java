package com.hybridtestgen.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation_runs")
public class EvaluationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generation_run_id", nullable = false)
    private Long generationRunId;

    @Column(name = "line_coverage")
    private Double lineCoverage = 0.0;

    @Column(name = "branch_coverage")
    private Double branchCoverage = 0.0;

    @Column(name = "mutation_score")
    private Double mutationScore = 0.0;

    @Column(name = "killed_mutants")
    private Integer killedMutants = 0;

    @Column(name = "survived_mutants")
    private Integer survivedMutants = 0;

    @Column(name = "total_mutants")
    private Integer totalMutants = 0;

    @Column(name = "jacoco_details", columnDefinition = "TEXT")
    private String jacocoDetails;

    @Column(name = "pit_details", columnDefinition = "TEXT")
    private String pitDetails;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    public EvaluationRun() {
        this.evaluatedAt = LocalDateTime.now();
    }

    public EvaluationRun(Long generationRunId, Double lineCoverage, Double branchCoverage, Double mutationScore) {
        this();
        this.generationRunId = generationRunId;
        this.lineCoverage = lineCoverage;
        this.branchCoverage = branchCoverage;
        this.mutationScore = mutationScore;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGenerationRunId() { return generationRunId; }
    public void setGenerationRunId(Long generationRunId) { this.generationRunId = generationRunId; }

    public Double getLineCoverage() { return lineCoverage; }
    public void setLineCoverage(Double lineCoverage) { this.lineCoverage = lineCoverage; }

    public Double getBranchCoverage() { return branchCoverage; }
    public void setBranchCoverage(Double branchCoverage) { this.branchCoverage = branchCoverage; }

    public Double getMutationScore() { return mutationScore; }
    public void setMutationScore(Double mutationScore) { this.mutationScore = mutationScore; }

    public Integer getKilledMutants() { return killedMutants; }
    public void setKilledMutants(Integer killedMutants) { this.killedMutants = killedMutants; }

    public Integer getSurvivedMutants() { return survivedMutants; }
    public void setSurvivedMutants(Integer survivedMutants) { this.survivedMutants = survivedMutants; }

    public Integer getTotalMutants() { return totalMutants; }
    public void setTotalMutants(Integer totalMutants) { this.totalMutants = totalMutants; }

    public String getJacocoDetails() { return jacocoDetails; }
    public void setJacocoDetails(String jacocoDetails) { this.jacocoDetails = jacocoDetails; }

    public String getPitDetails() { return pitDetails; }
    public void setPitDetails(String pitDetails) { this.pitDetails = pitDetails; }

    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }
}
