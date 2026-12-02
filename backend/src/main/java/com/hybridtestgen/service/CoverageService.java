package com.hybridtestgen.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.hybridtestgen.entity.Project;
import com.hybridtestgen.model.CoverageReport;
import com.hybridtestgen.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class CoverageService {

    private static final Logger log = LoggerFactory.getLogger(CoverageService.class);
    private final ProjectRepository projectRepository;
    private final XmlMapper xmlMapper = new XmlMapper();

    public CoverageService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public CoverageReport measureCoverage(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        Path rootDir = Paths.get(project.getRootDir());
        Path jacocoXml = rootDir.resolve("target/site/jacoco/jacoco.xml");

        // If report does not exist yet, trigger jacoco:report
        if (!Files.exists(jacocoXml)) {
            runJacocoReport(rootDir);
        }

        CoverageReport report = new CoverageReport();

        if (Files.exists(jacocoXml)) {
            try {
                parseJacocoXml(jacocoXml, report);
            } catch (Exception e) {
                log.error("Failed to parse JaCoCo XML: {}", jacocoXml, e);
            }
        } else {
            log.warn("JaCoCo report not found at: {}", jacocoXml);
            // Default empty metrics
            report.setLineCoveragePercentage(0.0);
            report.setBranchCoveragePercentage(0.0);
        }

        return report;
    }

    private void runJacocoReport(Path rootDir) {
        try {
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            List<String> command = new ArrayList<>();
            if (isWindows) {
                command.add("cmd.exe");
                command.add("/c");
                command.add("mvn jacoco:report -DfailIfNoTests=false");
            } else {
                command.add("mvn");
                command.add("jacoco:report");
                command.add("-DfailIfNoTests=false");
            }

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(rootDir.toFile());
            Process p = pb.start();
            p.waitFor(90, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Error running JaCoCo goal: {}", e.getMessage());
        }
    }

    private void parseJacocoXml(Path xmlFile, CoverageReport report) throws IOException {
        JsonNode root = xmlMapper.readTree(xmlFile.toFile());

        // Extract counters at root <report>
        JsonNode counters = root.path("counter");
        if (counters.isArray()) {
            for (JsonNode counter : counters) {
                String type = counter.path("type").asText();
                int missed = counter.path("missed").asInt(0);
                int covered = counter.path("covered").asInt(0);
                int total = missed + covered;

                if ("LINE".equalsIgnoreCase(type)) {
                    report.setCoveredLines(covered);
                    report.setTotalLines(total);
                    report.setLineCoveragePercentage(total > 0 ? (covered * 100.0 / total) : 0.0);
                } else if ("BRANCH".equalsIgnoreCase(type)) {
                    report.setCoveredBranches(covered);
                    report.setTotalBranches(total);
                    report.setBranchCoveragePercentage(total > 0 ? (covered * 100.0 / total) : 0.0);
                } else if ("INSTRUCTION".equalsIgnoreCase(type)) {
                    report.setCoveredInstructions(covered);
                    report.setTotalInstructions(total);
                }
            }
        }

        // Extract package & class level details
        JsonNode packages = root.path("package");
        if (packages.isArray()) {
            for (JsonNode pkg : packages) {
                extractClassesFromPackage(pkg, report);
            }
        } else if (!packages.isMissingNode()) {
            extractClassesFromPackage(packages, report);
        }
    }

    private void extractClassesFromPackage(JsonNode pkg, CoverageReport report) {
        JsonNode classes = pkg.path("class");
        if (classes.isArray()) {
            for (JsonNode cls : classes) {
                addClassCoverage(cls, report);
            }
        } else if (!classes.isMissingNode()) {
            addClassCoverage(classes, report);
        }
    }

    private void addClassCoverage(JsonNode cls, CoverageReport report) {
        String className = cls.path("name").asText().replace("/", ".");
        double lineCov = 0.0;
        double branchCov = 0.0;
        int missedBranches = 0;
        int coveredBranches = 0;

        JsonNode counters = cls.path("counter");
        if (counters.isArray()) {
            for (JsonNode counter : counters) {
                String type = counter.path("type").asText();
                int missed = counter.path("missed").asInt(0);
                int covered = counter.path("covered").asInt(0);
                int total = missed + covered;

                if ("LINE".equalsIgnoreCase(type)) {
                    lineCov = total > 0 ? (covered * 100.0 / total) : 0.0;
                } else if ("BRANCH".equalsIgnoreCase(type)) {
                    missedBranches = missed;
                    coveredBranches = covered;
                    branchCov = total > 0 ? (covered * 100.0 / total) : 0.0;
                }
            }
        }

        report.getClassCoverages().add(new CoverageReport.ClassCoverage(className, lineCov, branchCov, missedBranches, coveredBranches));

        if (missedBranches > 0) {
            report.getUncoveredBranchDescriptions().add(className + " has " + missedBranches + " uncovered decision branch(es)");
        }
    }
}
