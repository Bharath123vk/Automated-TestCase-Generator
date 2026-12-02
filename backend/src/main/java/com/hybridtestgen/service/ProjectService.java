package com.hybridtestgen.service;

import com.hybridtestgen.entity.Project;
import com.hybridtestgen.repository.ProjectRepository;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final Path workspacesRoot;

    public ProjectService(ProjectRepository projectRepository,
                          @Value("${app.workspace.dir:d:/Automated-TestCase-Generator/workspaces}") String workspaceDir) {
        this.projectRepository = projectRepository;
        this.workspacesRoot = Paths.get(workspaceDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.workspacesRoot);
        } catch (IOException e) {
            log.error("Failed to create workspaces directory: {}", workspaceDir, e);
        }
    }

    public List<Project> listProjects() {
        return projectRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Project> getProject(Long id) {
        return projectRepository.findById(id);
    }

    public Project uploadProjectZip(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "uploaded_project.zip";
        String projectName = originalFilename.replaceAll("(?i)\\.zip$", "");

        Project project = new Project(projectName, originalFilename, "UNKNOWN", "17", "");
        project = projectRepository.save(project);

        Path projectDir = workspacesRoot.resolve("project_" + project.getId());
        Files.createDirectories(projectDir);

        // Safe extraction (ZipSlip prevention)
        try (ZipInputStream zis = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path targetPath = projectDir.resolve(entry.getName()).normalize();
                if (!targetPath.startsWith(projectDir)) {
                    throw new SecurityException("ZipSlip security violation in zip entry: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(targetPath);
                } else {
                    Files.createDirectories(targetPath.getParent());
                    Files.copy(zis, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }

        // Locate real project root (handle zipped single folder wrapper)
        Path effectiveRoot = findEffectiveProjectRoot(projectDir);
        project.setRootDir(effectiveRoot.toString());
        detectBuildAndStructure(project, effectiveRoot);
        project.setStatus("UPLOADED");
        return projectRepository.save(project);
    }

    public Project createFromDirectory(String sourceDirPath, String name) throws IOException {
        Project project = new Project(name, name, "UNKNOWN", "17", "");
        project = projectRepository.save(project);

        Path targetDir = workspacesRoot.resolve("project_" + project.getId());
        Files.createDirectories(targetDir);

        Path sourceDir = Paths.get(sourceDirPath).toAbsolutePath().normalize();
        if (Files.exists(sourceDir)) {
            FileUtils.copyDirectory(sourceDir.toFile(), targetDir.toFile());
        }

        Path effectiveRoot = findEffectiveProjectRoot(targetDir);
        project.setRootDir(effectiveRoot.toString());
        detectBuildAndStructure(project, effectiveRoot);
        project.setStatus("UPLOADED");
        return projectRepository.save(project);
    }

    public Map<String, Object> validateProject(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        Path root = Paths.get(project.getRootDir());
        Map<String, Object> result = new LinkedHashMap<>();

        boolean hasPom = Files.exists(root.resolve("pom.xml"));
        boolean hasGradle = Files.exists(root.resolve("build.gradle")) || Files.exists(root.resolve("build.gradle.kts"));
        boolean hasSource = Files.exists(root.resolve("src/main/java"));

        long javaFileCount = 0;
        if (hasSource) {
            try (var stream = Files.walk(root.resolve("src/main/java"))) {
                javaFileCount = stream.filter(p -> p.toString().endsWith(".java")).count();
            } catch (IOException ignored) {}
        }

        boolean valid = (hasPom || hasGradle) && hasSource && javaFileCount > 0;
        result.put("valid", valid);
        result.put("hasPomXml", hasPom);
        result.put("hasGradle", hasGradle);
        result.put("hasSourceDirectory", hasSource);
        result.put("javaFileCount", javaFileCount);
        result.put("buildTool", project.getBuildTool());
        result.put("javaVersion", project.getJavaVersion());
        result.put("projectPath", project.getRootDir());

        if (valid) {
            project.setStatus("VALIDATED");
            projectRepository.save(project);
        } else {
            project.setStatus("INVALID");
            projectRepository.save(project);
        }

        return result;
    }

    private Path findEffectiveProjectRoot(Path startDir) {
        if (Files.exists(startDir.resolve("pom.xml")) || Files.exists(startDir.resolve("build.gradle"))) {
            return startDir;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(startDir)) {
            for (Path child : stream) {
                if (Files.isDirectory(child) && (Files.exists(child.resolve("pom.xml")) || Files.exists(child.resolve("build.gradle")))) {
                    return child;
                }
            }
        } catch (IOException ignored) {}
        return startDir;
    }

    private void detectBuildAndStructure(Project project, Path root) {
        if (Files.exists(root.resolve("pom.xml"))) {
            project.setBuildTool("MAVEN");
        } else if (Files.exists(root.resolve("build.gradle")) || Files.exists(root.resolve("build.gradle.kts"))) {
            project.setBuildTool("GRADLE");
        } else {
            project.setBuildTool("UNKNOWN");
        }
        project.setJavaVersion("17");
    }
}
