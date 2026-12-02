package com.hybridtestgen.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "upload_name")
    private String uploadName;

    @Column(name = "build_tool")
    private String buildTool; // MAVEN or GRADLE

    @Column(name = "java_version")
    private String javaVersion;

    @Column(nullable = false)
    private String status; // UPLOADED, VALIDATED, ANALYZED, GENERATING, EXECUTING, EVALUATED, COMPLETED, FAILED

    @Column(name = "root_dir", length = 1024)
    private String rootDir;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Project() {
        this.createdAt = LocalDateTime.now();
        this.status = "UPLOADED";
    }

    public Project(String name, String uploadName, String buildTool, String javaVersion, String rootDir) {
        this();
        this.name = name;
        this.uploadName = uploadName;
        this.buildTool = buildTool;
        this.javaVersion = javaVersion;
        this.rootDir = rootDir;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUploadName() { return uploadName; }
    public void setUploadName(String uploadName) { this.uploadName = uploadName; }

    public String getBuildTool() { return buildTool; }
    public void setBuildTool(String buildTool) { this.buildTool = buildTool; }

    public String getJavaVersion() { return javaVersion; }
    public void setJavaVersion(String javaVersion) { this.javaVersion = javaVersion; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRootDir() { return rootDir; }
    public void setRootDir(String rootDir) { this.rootDir = rootDir; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
