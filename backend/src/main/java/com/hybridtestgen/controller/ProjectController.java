package com.hybridtestgen.controller;

import com.hybridtestgen.entity.EvaluationRun;
import com.hybridtestgen.entity.GenerationRun;
import com.hybridtestgen.entity.Project;
import com.hybridtestgen.model.AnalysisResult;
import com.hybridtestgen.model.ExecutionResult;
import com.hybridtestgen.model.PipelineSummary;
import com.hybridtestgen.repository.GenerationRunRepository;
import com.hybridtestgen.service.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {

    private final ProjectService projectService;
    private final StaticAnalysisService staticAnalysisService;
    private final BuildExecutionService buildExecutionService;
    private final CoverageService coverageService;
    private final MutationTestingService mutationTestingService;
    private final PipelineOrchestratorService pipelineOrchestratorService;
    private final ReportService reportService;
    private final GenerationRunRepository generationRunRepository;

    public ProjectController(ProjectService projectService,
                             StaticAnalysisService staticAnalysisService,
                             BuildExecutionService buildExecutionService,
                             CoverageService coverageService,
                             MutationTestingService mutationTestingService,
                             PipelineOrchestratorService pipelineOrchestratorService,
                             ReportService reportService,
                             GenerationRunRepository generationRunRepository) {
        this.projectService = projectService;
        this.staticAnalysisService = staticAnalysisService;
        this.buildExecutionService = buildExecutionService;
        this.coverageService = coverageService;
        this.mutationTestingService = mutationTestingService;
        this.pipelineOrchestratorService = pipelineOrchestratorService;
        this.reportService = reportService;
        this.generationRunRepository = generationRunRepository;
    }

    @GetMapping
    public List<Project> listProjects() {
        return projectService.listProjects();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProject(@PathVariable Long id) {
        return projectService.getProject(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Project> uploadProject(@RequestParam("file") MultipartFile file) throws IOException {
        Project project = projectService.uploadProjectZip(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    @PostMapping("/sample")
    public ResponseEntity<Project> loadSampleProject() throws IOException {
        String samplePath = Paths.get("sample-projects/banking-service").toAbsolutePath().toString();
        Project project = projectService.createFromDirectory(samplePath, "Banking Service Benchmark");
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    @PostMapping("/{id}/validate")
    public ResponseEntity<Map<String, Object>> validateProject(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.validateProject(id));
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<AnalysisResult> analyzeProject(@PathVariable Long id) throws IOException {
        return ResponseEntity.ok(staticAnalysisService.analyzeProject(id));
    }

    @PostMapping("/{id}/generate")
    public ResponseEntity<GenerationRun> generateTests(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "1") int iteration) throws Exception {
        GenerationRun run = pipelineOrchestratorService.runGenerationStep(id, iteration, Collections.emptyList());
        return ResponseEntity.ok(run);
    }

    @PostMapping("/{id}/execute")
    public ResponseEntity<ExecutionResult> executeTests(@PathVariable Long id,
                                                        @RequestParam(required = false) Long generationRunId) {
        if (generationRunId == null) {
            generationRunId = generationRunRepository.findFirstByProjectIdOrderByIterationDesc(id)
                    .map(GenerationRun::getId).orElse(null);
        }
        return ResponseEntity.ok(buildExecutionService.compileAndExecute(id, generationRunId));
    }

    @PostMapping("/{id}/evaluate")
    public ResponseEntity<EvaluationRun> evaluateTests(@PathVariable Long id,
                                                       @RequestParam(required = false) Long generationRunId) {
        if (generationRunId == null) {
            generationRunId = generationRunRepository.findFirstByProjectIdOrderByIterationDesc(id)
                    .map(GenerationRun::getId).orElseThrow(() -> new IllegalStateException("No generation run found"));
        }
        return ResponseEntity.ok(pipelineOrchestratorService.runEvaluationStep(id, generationRunId));
    }

    @PostMapping("/{id}/refine")
    public ResponseEntity<EvaluationRun> refineTests(@PathVariable Long id) throws Exception {
        // Find latest iteration
        List<GenerationRun> runs = generationRunRepository.findByProjectIdOrderByIterationAsc(id);
        int nextIteration = runs.size() + 1;
        PipelineSummary summary = reportService.getFullReport(id);

        GenerationRun genRun = pipelineOrchestratorService.runGenerationStep(id, nextIteration, summary.getFeedbackItems());
        EvaluationRun evalRun = pipelineOrchestratorService.runEvaluationStep(id, genRun.getId());
        return ResponseEntity.ok(evalRun);
    }

    @PostMapping("/{id}/pipeline")
    public ResponseEntity<PipelineSummary> runFullPipeline(@PathVariable Long id,
                                                           @RequestParam(defaultValue = "2") int maxIterations) throws Exception {
        return ResponseEntity.ok(pipelineOrchestratorService.executeFullPipeline(id, maxIterations));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<PipelineSummary> getReport(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getFullReport(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadTestSuite(@PathVariable Long id) throws IOException {
        byte[] zipData = reportService.bundleTestArtifactsZip(id);
        ByteArrayResource resource = new ByteArrayResource(zipData);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"project_" + id + "_refined_tests.zip\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(zipData.length)
                .body(resource);
    }
}
