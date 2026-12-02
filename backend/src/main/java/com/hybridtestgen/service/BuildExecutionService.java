package com.hybridtestgen.service;

import com.hybridtestgen.entity.Project;
import com.hybridtestgen.entity.TestArtifact;
import com.hybridtestgen.model.ExecutionResult;
import com.hybridtestgen.repository.ProjectRepository;
import com.hybridtestgen.repository.TestArtifactRepository;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class BuildExecutionService {

    private static final Logger log = LoggerFactory.getLogger(BuildExecutionService.class);
    private static final long BUILD_TIMEOUT_MINUTES = 3;

    private final ProjectRepository projectRepository;
    private final TestArtifactRepository testArtifactRepository;

    public BuildExecutionService(ProjectRepository projectRepository,
                                 TestArtifactRepository testArtifactRepository) {
        this.projectRepository = projectRepository;
        this.testArtifactRepository = testArtifactRepository;
    }

    public TestArtifact writeTestArtifact(Long generationRunId, Path projectRoot, String packageName, String className, String testCode) throws IOException {
        String testClassName = className.endsWith("Test") ? className : className + "Test";
        Path testDir = projectRoot.resolve("src/test/java").resolve(packageName.replace(".", "/"));
        Files.createDirectories(testDir);

        Path testFile = testDir.resolve(testClassName + ".java");
        Files.writeString(testFile, testCode, StandardCharsets.UTF_8);

        String checksum = DigestUtils.sha256Hex(testCode);
        TestArtifact artifact = new TestArtifact(generationRunId, testFile.toString().replace("\\", "/"), testClassName, testCode);
        artifact.setChecksum(checksum);
        return testArtifactRepository.save(artifact);
    }

    public ExecutionResult compileAndExecute(Long projectId, Long generationRunId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        Path rootDir = Paths.get(project.getRootDir());
        ExecutionResult result = new ExecutionResult();

        try {
            // 1. Run Maven compile and test
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            List<String> command = new ArrayList<>();
            if (isWindows) {
                command.add("cmd.exe");
                command.add("/c");
                command.add("mvn clean test -DfailIfNoTests=false");
            } else {
                command.add("mvn");
                command.add("clean");
                command.add("test");
                command.add("-DfailIfNoTests=false");
            }

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(rootDir.toFile());
            pb.redirectErrorStream(true);

            // Redact unnecessary environment variables
            Map<String, String> env = pb.environment();
            env.put("MAVEN_OPTS", "-Xmx1024m");

            Process process = pb.start();

            StringBuilder logOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logOutput.append(line).append("\n");
                    if (line.contains("[ERROR]") && (line.contains(".java:") || line.contains("cannot find symbol") || line.contains("incompatible types"))) {
                        result.getCompilationErrors().add(line.trim());
                    }
                    if (line.contains("FAILURE") || line.contains("Failed tests:") || line.contains("Failures:")) {
                        result.getFailureDetails().add(line.trim());
                    }
                }
            }

            boolean completed = process.waitFor(BUILD_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            if (!completed) {
                process.destroyForcibly();
                result.setSuccess(false);
                result.setLogs(logOutput + "\n[ERROR] Build execution timed out after " + BUILD_TIMEOUT_MINUTES + " minutes.");
                return result;
            }

            int exitCode = process.exitValue();
            result.setExitCode(exitCode);
            result.setLogs(logOutput.toString());
            result.setSuccess(exitCode == 0 && result.getCompilationErrors().isEmpty());

            parseSurefireTestSummary(result, logOutput.toString());

            // Update artifacts in database
            if (generationRunId != null) {
                List<TestArtifact> artifacts = testArtifactRepository.findByGenerationRunId(generationRunId);
                for (TestArtifact a : artifacts) {
                    a.setCompileStatus(result.getCompilationErrors().isEmpty() ? "SUCCESS" : "FAILED");
                    a.setExecutionStatus(result.isSuccess() ? "PASSED" : "FAILED");
                    if (!result.isSuccess()) {
                        a.setErrorOutput(String.join("\n", result.getCompilationErrors().isEmpty() ? result.getFailureDetails() : result.getCompilationErrors()));
                    }
                    testArtifactRepository.save(a);
                }
            }

            project.setStatus(result.isSuccess() ? "EXECUTED" : "EXECUTION_FAILED");
            projectRepository.save(project);

        } catch (Exception e) {
            log.error("Build execution failed", e);
            result.setSuccess(false);
            result.setLogs("Execution exception: " + e.getMessage());
            result.getCompilationErrors().add(e.getMessage());
        }

        return result;
    }

    private void parseSurefireTestSummary(ExecutionResult result, String logs) {
        // Look for: Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
        Pattern p = Pattern.compile("Tests run:\\s*(\\d+),\\s*Failures:\\s*(\\d+),\\s*Errors:\\s*(\\d+),\\s*Skipped:\\s*(\\d+)");
        Matcher m = p.matcher(logs);
        int totalRun = 0;
        int totalFailures = 0;
        int totalSkipped = 0;

        while (m.find()) {
            totalRun += Integer.parseInt(m.group(1));
            totalFailures += Integer.parseInt(m.group(2)) + Integer.parseInt(m.group(3));
            totalSkipped += Integer.parseInt(m.group(4));
        }

        result.setTestsRun(totalRun);
        result.setTestsFailed(totalFailures);
        result.setTestsSkipped(totalSkipped);
        result.setTestsPassed(Math.max(0, totalRun - totalFailures - totalSkipped));
    }
}
