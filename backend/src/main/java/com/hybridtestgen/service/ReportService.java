package com.hybridtestgen.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hybridtestgen.entity.*;
import com.hybridtestgen.model.PipelineSummary;
import com.hybridtestgen.repository.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class ReportService {

    private final ProjectRepository projectRepository;
    private final AnalysisRunRepository analysisRunRepository;
    private final MethodAnalysisRepository methodAnalysisRepository;
    private final GenerationRunRepository generationRunRepository;
    private final TestArtifactRepository testArtifactRepository;
    private final EvaluationRunRepository evaluationRunRepository;
    private final FeedbackItemRepository feedbackItemRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ReportService(ProjectRepository projectRepository,
                         AnalysisRunRepository analysisRunRepository,
                         MethodAnalysisRepository methodAnalysisRepository,
                         GenerationRunRepository generationRunRepository,
                         TestArtifactRepository testArtifactRepository,
                         EvaluationRunRepository evaluationRunRepository,
                         FeedbackItemRepository feedbackItemRepository) {
        this.projectRepository = projectRepository;
        this.analysisRunRepository = analysisRunRepository;
        this.methodAnalysisRepository = methodAnalysisRepository;
        this.generationRunRepository = generationRunRepository;
        this.testArtifactRepository = testArtifactRepository;
        this.evaluationRunRepository = evaluationRunRepository;
        this.feedbackItemRepository = feedbackItemRepository;
    }

    public PipelineSummary getFullReport(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        PipelineSummary summary = new PipelineSummary();
        summary.setProject(project);

        analysisRunRepository.findFirstByProjectIdOrderByRunNumberDesc(projectId).ifPresent(ar -> {
            summary.setAnalysisRun(ar);
            summary.setMethodAnalyses(methodAnalysisRepository.findByAnalysisRunId(ar.getId()));
        });

        List<GenerationRun> genRuns = generationRunRepository.findByProjectIdOrderByIterationAsc(projectId);
        summary.setGenerationRuns(genRuns);

        List<Long> genIds = genRuns.stream().map(GenerationRun::getId).toList();
        if (!genIds.isEmpty()) {
            List<TestArtifact> artifacts = new ArrayList<>();
            for (Long gid : genIds) {
                artifacts.addAll(testArtifactRepository.findByGenerationRunId(gid));
            }
            summary.setTestArtifacts(artifacts);

            List<EvaluationRun> evalRuns = evaluationRunRepository.findByGenerationRunIdIn(genIds);
            summary.setEvaluationRuns(evalRuns);

            List<Long> evalIds = evalRuns.stream().map(EvaluationRun::getId).toList();
            if (!evalIds.isEmpty()) {
                summary.setFeedbackItems(feedbackItemRepository.findByEvaluationRunIdIn(evalIds));
            }
        }

        return summary;
    }

    public byte[] bundleTestArtifactsZip(Long projectId) throws IOException {
        List<GenerationRun> genRuns = generationRunRepository.findByProjectIdOrderByIterationAsc(projectId);
        if (genRuns.isEmpty()) {
            return new byte[0];
        }

        // Get latest generation run artifacts
        GenerationRun latest = genRuns.get(genRuns.size() - 1);
        List<TestArtifact> artifacts = testArtifactRepository.findByGenerationRunId(latest.getId());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (TestArtifact artifact : artifacts) {
                String entryName = artifact.getClassName() + ".java";
                ZipEntry entry = new ZipEntry(entryName);
                zos.putNextEntry(entry);
                zos.write(artifact.getTestCode().getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }

        return baos.toByteArray();
    }
}
