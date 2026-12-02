package com.hybridtestgen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "feedback_items")
public class FeedbackItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "evaluation_run_id", nullable = false)
    private Long evaluationRunId;

    @Column(nullable = false)
    private String category; // UNCOVERED_BRANCH, SURVIVING_MUTANT, COMPILATION_ERROR, RUNTIME_FAILURE

    @Column(nullable = false)
    private String target; // class, method, or line info

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "refinement_action", columnDefinition = "TEXT")
    private String refinementAction;

    @Column(name = "resolved_status")
    private Boolean resolvedStatus = false;

    public FeedbackItem() {}

    public FeedbackItem(Long evaluationRunId, String category, String target, String description, String refinementAction) {
        this.evaluationRunId = evaluationRunId;
        this.category = category;
        this.target = target;
        this.description = description;
        this.refinementAction = refinementAction;
        this.resolvedStatus = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEvaluationRunId() { return evaluationRunId; }
    public void setEvaluationRunId(Long evaluationRunId) { this.evaluationRunId = evaluationRunId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRefinementAction() { return refinementAction; }
    public void setRefinementAction(String refinementAction) { this.refinementAction = refinementAction; }

    public Boolean getResolvedStatus() { return resolvedStatus; }
    public void setResolvedStatus(Boolean resolvedStatus) { this.resolvedStatus = resolvedStatus; }
}
