package com.hybridtestgen.model;

import com.hybridtestgen.entity.*;
import java.util.ArrayList;
import java.util.List;

public class PipelineSummary {
    private Project project;
    private AnalysisRun analysisRun;
    private List<MethodAnalysis> methodAnalyses = new ArrayList<>();
    private List<GenerationRun> generationRuns = new ArrayList<>();
    private List<TestArtifact> testArtifacts = new ArrayList<>();
    private List<EvaluationRun> evaluationRuns = new ArrayList<>();
    private List<FeedbackItem> feedbackItems = new ArrayList<>();

    public PipelineSummary() {}

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public AnalysisRun getAnalysisRun() { return analysisRun; }
    public void setAnalysisRun(AnalysisRun analysisRun) { this.analysisRun = analysisRun; }

    public List<MethodAnalysis> getMethodAnalyses() { return methodAnalyses; }
    public void setMethodAnalyses(List<MethodAnalysis> methodAnalyses) { this.methodAnalyses = methodAnalyses; }

    public List<GenerationRun> getGenerationRuns() { return generationRuns; }
    public void setGenerationRuns(List<GenerationRun> generationRuns) { this.generationRuns = generationRuns; }

    public List<TestArtifact> getTestArtifacts() { return testArtifacts; }
    public void setTestArtifacts(List<TestArtifact> testArtifacts) { this.testArtifacts = testArtifacts; }

    public List<EvaluationRun> getEvaluationRuns() { return evaluationRuns; }
    public void setEvaluationRuns(List<EvaluationRun> evaluationRuns) { this.evaluationRuns = evaluationRuns; }

    public List<FeedbackItem> getFeedbackItems() { return feedbackItems; }
    public void setFeedbackItems(List<FeedbackItem> feedbackItems) { this.feedbackItems = feedbackItems; }
}
