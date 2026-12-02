package com.hybridtestgen.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hybridtestgen.entity.*;
import com.hybridtestgen.model.*;
import com.hybridtestgen.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class PipelineOrchestratorService {

    private static final Logger log = LoggerFactory.getLogger(PipelineOrchestratorService.class);

    private final ProjectRepository projectRepository;
    private final AnalysisRunRepository analysisRunRepository;
    private final MethodAnalysisRepository methodAnalysisRepository;
    private final GenerationRunRepository generationRunRepository;
    private final TestArtifactRepository testArtifactRepository;
    private final EvaluationRunRepository evaluationRunRepository;
    private final FeedbackItemRepository feedbackItemRepository;

    private final ProjectService projectService;
    private final StaticAnalysisService staticAnalysisService;
    private final PromptService promptService;
    private final TestGenerationService testGenerationService;
    private final BuildExecutionService buildExecutionService;
    private final CoverageService coverageService;
    private final MutationTestingService mutationTestingService;
    private final FeedbackService feedbackService;
    private final ReportService reportService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PipelineOrchestratorService(ProjectRepository projectRepository,
                                       AnalysisRunRepository analysisRunRepository,
                                       MethodAnalysisRepository methodAnalysisRepository,
                                       GenerationRunRepository generationRunRepository,
                                       TestArtifactRepository testArtifactRepository,
                                       EvaluationRunRepository evaluationRunRepository,
                                       FeedbackItemRepository feedbackItemRepository,
                                       ProjectService projectService,
                                       StaticAnalysisService staticAnalysisService,
                                       PromptService promptService,
                                       TestGenerationService testGenerationService,
                                       BuildExecutionService buildExecutionService,
                                       CoverageService coverageService,
                                       MutationTestingService mutationTestingService,
                                       FeedbackService feedbackService,
                                       ReportService reportService) {
        this.projectRepository = projectRepository;
        this.analysisRunRepository = analysisRunRepository;
        this.methodAnalysisRepository = methodAnalysisRepository;
        this.generationRunRepository = generationRunRepository;
        this.testArtifactRepository = testArtifactRepository;
        this.evaluationRunRepository = evaluationRunRepository;
        this.feedbackItemRepository = feedbackItemRepository;
        this.projectService = projectService;
        this.staticAnalysisService = staticAnalysisService;
        this.promptService = promptService;
        this.testGenerationService = testGenerationService;
        this.buildExecutionService = buildExecutionService;
        this.coverageService = coverageService;
        this.mutationTestingService = mutationTestingService;
        this.feedbackService = feedbackService;
        this.reportService = reportService;
    }

    public GenerationRun runGenerationStep(Long projectId, int iteration, List<FeedbackItem> feedbackItems) throws Exception {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        AnalysisRun analysisRun = analysisRunRepository.findFirstByProjectIdOrderByRunNumberDesc(projectId)
                .orElseThrow(() -> new IllegalStateException("Run static analysis before test generation"));

        List<MethodAnalysis> methodAnalyses = methodAnalysisRepository.findByAnalysisRunId(analysisRun.getId());
        Path rootDir = Paths.get(project.getRootDir());

        LLMSettingsDto settings = testGenerationService.getSettings();
        GenerationRun genRun = new GenerationRun(projectId, iteration, settings.getProvider(), settings.getModelName(), "");
        genRun = generationRunRepository.save(genRun);

        // Group methods by class
        Map<String, List<MethodAnalysis>> classToMethods = new HashMap<>();
        for (MethodAnalysis ma : methodAnalyses) {
            classToMethods.computeIfAbsent(ma.getClassName(), k -> new ArrayList<>()).add(ma);
        }

        StringBuilder aggregatePrompt = new StringBuilder();

        for (Map.Entry<String, List<MethodAnalysis>> entry : classToMethods.entrySet()) {
            String fullClassName = entry.getKey();
            List<MethodAnalysis> methods = entry.getValue();

            String pkg = "";
            String simpleName = fullClassName;
            if (fullClassName.contains(".")) {
                int lastDot = fullClassName.lastIndexOf('.');
                pkg = fullClassName.substring(0, lastDot);
                simpleName = fullClassName.substring(lastDot + 1);
            }

            ClassAnalysisInfo cInfo = new ClassAnalysisInfo();
            cInfo.setPackageName(pkg);
            cInfo.setClassName(simpleName);
            cInfo.setFullQualifiedName(fullClassName);

            String prompt;
            if (iteration == 1 || feedbackItems == null || feedbackItems.isEmpty()) {
                prompt = promptService.buildInitialPrompt(cInfo, methods);
            } else {
                // Find previous test code if refining
                String previousTestCode = "";
                List<GenerationRun> pastRuns = generationRunRepository.findByProjectIdOrderByIterationAsc(projectId);
                if (pastRuns.size() > 1) {
                    GenerationRun prevRun = pastRuns.get(pastRuns.size() - 2);
                    List<TestArtifact> pastArtifacts = testArtifactRepository.findByGenerationRunId(prevRun.getId());
                    for (TestArtifact pa : pastArtifacts) {
                        if (pa.getClassName().equals(simpleName + "Test")) {
                            previousTestCode = pa.getTestCode();
                            break;
                        }
                    }
                }
                prompt = promptService.buildRefinementPrompt(cInfo, methods, previousTestCode, feedbackItems, iteration);
            }

            aggregatePrompt.append(prompt).append("\n---\n");

            String generatedCode = testGenerationService.generateTests(prompt, cInfo, methods, feedbackItems, iteration);
            buildExecutionService.writeTestArtifact(genRun.getId(), rootDir, pkg, simpleName, generatedCode);
        }

        genRun.setPromptText(aggregatePrompt.toString());
        genRun.setStatus("GENERATED");
        return generationRunRepository.save(genRun);
    }

    public EvaluationRun runEvaluationStep(Long projectId, Long generationRunId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        // 1. Run Maven compile and test
        ExecutionResult execResult = buildExecutionService.compileAndExecute(projectId, generationRunId);

        // 2. Measure JaCoCo Coverage
        CoverageReport coverageReport = coverageService.measureCoverage(projectId);

        // 3. Measure PIT Mutation Testing
        MutationReport mutationReport = mutationTestingService.runAndEvaluateMutationTesting(projectId);

        // 4. Record EvaluationRun
        EvaluationRun evalRun = new EvaluationRun(
                generationRunId,
                coverageReport.getLineCoveragePercentage(),
                coverageReport.getBranchCoveragePercentage(),
                mutationReport.getMutationScore()
        );
        evalRun.setKilledMutants(mutationReport.getKilledMutants());
        evalRun.setSurvivedMutants(mutationReport.getSurvivedMutants());
        evalRun.setTotalMutants(mutationReport.getTotalMutants());

        try {
            evalRun.setJacocoDetails(objectMapper.writeValueAsString(coverageReport));
            evalRun.setPitDetails(objectMapper.writeValueAsString(mutationReport));
        } catch (Exception ignored) {}

        evalRun = evaluationRunRepository.save(evalRun);

        // 5. Generate Feedback items for potential next iteration
        feedbackService.deriveFeedback(evalRun.getId(), execResult, coverageReport, mutationReport);

        project.setStatus("EVALUATED");
        projectRepository.save(project);

        return evalRun;
    }

    public PipelineSummary executeFullPipeline(Long projectId, int maxIterations) throws Exception {
        log.info("Starting Full Automated Pipeline for Project ID: {}, maxIterations: {}", projectId, maxIterations);

        // 1. Validate
        projectService.validateProject(projectId);

        // 2. Static Analysis with JavaParser
        staticAnalysisService.analyzeProject(projectId);

        List<FeedbackItem> feedback = new ArrayList<>();

        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            log.info("Executing Pipeline Iteration {}/{}", iteration, maxIterations);

            // 3 & 4. Prompt construction & LLM Generation
            GenerationRun genRun = runGenerationStep(projectId, iteration, feedback);

            // 5 & 6. Compilation, Execution, JaCoCo, and PIT Evaluation
            EvaluationRun evalRun = runEvaluationStep(projectId, genRun.getId());

            // Check stopping criteria (e.g. 100% line & branch coverage and 0 surviving mutants)
            if (evalRun.getLineCoverage() >= 95.0 && evalRun.getBranchCoverage() >= 95.0 && evalRun.getSurvivedMutants() == 0) {
                log.info("Stopping criteria met at iteration {}", iteration);
                break;
            }

            // Retrieve newly generated feedback for next iteration
            feedback = feedbackItemRepository.findByEvaluationRunId(evalRun.getId());
            if (feedback.isEmpty()) {
                log.info("No further refinement feedback generated; stopping pipeline.");
                break;
            }
        }

        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStatus("COMPLETED");
        projectRepository.save(project);

        return reportService.getFullReport(projectId);
    }
}
