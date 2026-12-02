package com.hybridtestgen.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.hybridtestgen.entity.Project;
import com.hybridtestgen.model.MutantDetail;
import com.hybridtestgen.model.MutationReport;
import com.hybridtestgen.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class MutationTestingService {

    private static final Logger log = LoggerFactory.getLogger(MutationTestingService.class);
    private static final long PIT_TIMEOUT_MINUTES = 3;

    private final ProjectRepository projectRepository;
    private final XmlMapper xmlMapper = new XmlMapper();

    public MutationTestingService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public MutationReport runAndEvaluateMutationTesting(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        Path rootDir = Paths.get(project.getRootDir());
        MutationReport report = new MutationReport();

        // 1. Run PIT Maven goal
        runPitMavenGoal(rootDir);

        // 2. Locate mutations.xml
        Path pitXml = findLatestPitXml(rootDir);
        if (pitXml != null && Files.exists(pitXml)) {
            try {
                parsePitXml(pitXml, report);
            } catch (Exception e) {
                log.error("Failed to parse PIT XML at {}: {}", pitXml, e.getMessage());
            }
        } else {
            log.warn("PIT mutations.xml not found in project target directory.");
            report.setMutationScore(0.0);
        }

        return report;
    }

    private void runPitMavenGoal(Path rootDir) {
        try {
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            List<String> command = new ArrayList<>();
            if (isWindows) {
                command.add("cmd.exe");
                command.add("/c");
                command.add("mvn org.pitest:pitest-maven:mutationCoverage -DoutputFormats=XML,HTML -DfailIfNoTests=false");
            } else {
                command.add("mvn");
                command.add("org.pitest:pitest-maven:mutationCoverage");
                command.add("-DoutputFormats=XML,HTML");
                command.add("-DfailIfNoTests=false");
            }

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(rootDir.toFile());
            pb.redirectErrorStream(true);

            Process process = pb.start();
            process.waitFor(PIT_TIMEOUT_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("Failed to execute PIT mutation testing: {}", e.getMessage());
        }
    }

    private Path findLatestPitXml(Path rootDir) {
        Path pitDir = rootDir.resolve("target/pit-reports");
        if (!Files.exists(pitDir)) return null;

        // Try direct file first
        if (Files.exists(pitDir.resolve("mutations.xml"))) {
            return pitDir.resolve("mutations.xml");
        }

        // Search recursively for timestamped folders
        try (Stream<Path> stream = Files.walk(pitDir, 3)) {
            return stream.filter(p -> p.getFileName().toString().equals("mutations.xml"))
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified()))
                    .orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    private void parsePitXml(Path xmlFile, MutationReport report) throws IOException {
        JsonNode root = xmlMapper.readTree(xmlFile.toFile());
        JsonNode mutations = root.path("mutation");

        int total = 0;
        int killed = 0;
        int survived = 0;
        int noCoverage = 0;

        List<JsonNode> mutationList = new ArrayList<>();
        if (mutations.isArray()) {
            for (JsonNode m : mutations) mutationList.add(m);
        } else if (!mutations.isMissingNode()) {
            mutationList.add(mutations);
        }

        for (JsonNode m : mutationList) {
            total++;
            String status = m.path("status").asText();
            String mutatedClass = m.path("mutatedClass").asText();
            String mutatedMethod = m.path("mutatedMethod").asText();
            int line = m.path("lineNumber").asInt();
            String mutator = m.path("mutator").asText();
            String simpleMutator = mutator.substring(mutator.lastIndexOf('.') + 1);
            String killingTest = m.path("killingTest").asText("");
            String description = m.path("description").asText("");

            if ("KILLED".equalsIgnoreCase(status)) {
                killed++;
            } else if ("SURVIVED".equalsIgnoreCase(status)) {
                survived++;
                report.getSurvivingMutantSuggestions().add("Surviving mutant in " + mutatedClass + "." + mutatedMethod + "() at line " + line + ": [" + simpleMutator + "] " + description);
            } else if ("NO_COVERAGE".equalsIgnoreCase(status)) {
                noCoverage++;
                report.getSurvivingMutantSuggestions().add("No coverage for mutant in " + mutatedClass + "." + mutatedMethod + "() at line " + line + ": [" + simpleMutator + "]");
            }

            report.getMutants().add(new MutantDetail(mutatedClass, mutatedMethod, line, simpleMutator, status, killingTest, description));
        }

        report.setTotalMutants(total);
        report.setKilledMutants(killed);
        report.setSurvivedMutants(survived);
        report.setNoCoverageMutants(noCoverage);
        report.setMutationScore(total > 0 ? (killed * 100.0 / total) : 0.0);
    }
}
