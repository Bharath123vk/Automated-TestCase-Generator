package com.hybridtestgen.model;

import java.util.ArrayList;
import java.util.List;

public class ClassAnalysisInfo {
    private String packageName;
    private String className;
    private String fullQualifiedName;
    private String filePath;
    private List<String> imports = new ArrayList<>();
    private List<MethodAnalysisInfo> methods = new ArrayList<>();

    public ClassAnalysisInfo() {}

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getFullQualifiedName() { return fullQualifiedName; }
    public void setFullQualifiedName(String fullQualifiedName) { this.fullQualifiedName = fullQualifiedName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public List<String> getImports() { return imports; }
    public void setImports(List<String> imports) { this.imports = imports; }

    public List<MethodAnalysisInfo> getMethods() { return methods; }
    public void setMethods(List<MethodAnalysisInfo> methods) { this.methods = methods; }
}
