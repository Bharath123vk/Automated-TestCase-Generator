package com.hybridtestgen.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "generation_runs")
public class GenerationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(nullable = false)
    private Integer iteration = 1;

    @Column(name = "model_provider")
    private String modelProvider;

    @Column(name = "model_name")
    private String modelName;

    @Column(name = "prompt_version")
    private String promptVersion = "v1.0";

    @Column(columnDefinition = "TEXT")
    private String promptText;

    @Column(nullable = false)
    private String status; // GENERATED, COMPILED, EXECUTION_FAILED, EVALUATED

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public GenerationRun() {
        this.createdAt = LocalDateTime.now();
        this.status = "GENERATED";
    }

    public GenerationRun(Long projectId, Integer iteration, String modelProvider, String modelName, String promptText) {
        this();
        this.projectId = projectId;
        this.iteration = iteration;
        this.modelProvider = modelProvider;
        this.modelName = modelName;
        this.promptText = promptText;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Integer getIteration() { return iteration; }
    public void setIteration(Integer iteration) { this.iteration = iteration; }

    public String getModelProvider() { return modelProvider; }
    public void setModelProvider(String modelProvider) { this.modelProvider = modelProvider; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getPromptVersion() { return promptVersion; }
    public void setPromptVersion(String promptVersion) { this.promptVersion = promptVersion; }

    public String getPromptText() { return promptText; }
    public void setPromptText(String promptText) { this.promptText = promptText; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
