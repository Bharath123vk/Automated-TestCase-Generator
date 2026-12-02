package com.hybridtestgen.service;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hybridtestgen.entity.AnalysisRun;
import com.hybridtestgen.entity.MethodAnalysis;
import com.hybridtestgen.entity.Project;
import com.hybridtestgen.model.*;
import com.hybridtestgen.repository.AnalysisRunRepository;
import com.hybridtestgen.repository.MethodAnalysisRepository;
import com.hybridtestgen.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class StaticAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(StaticAnalysisService.class);

    private final ProjectRepository projectRepository;
    private final AnalysisRunRepository analysisRunRepository;
    private final MethodAnalysisRepository methodAnalysisRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StaticAnalysisService(ProjectRepository projectRepository,
                                 AnalysisRunRepository analysisRunRepository,
                                 MethodAnalysisRepository methodAnalysisRepository) {
        this.projectRepository = projectRepository;
        this.analysisRunRepository = analysisRunRepository;
        this.methodAnalysisRepository = methodAnalysisRepository;
    }

    public AnalysisResult analyzeProject(Long projectId) throws IOException {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        Path rootDir = Paths.get(project.getRootDir());
        Path sourceDir = rootDir.resolve("src/main/java");

        if (!Files.exists(sourceDir)) {
            throw new IllegalStateException("Source directory not found: " + sourceDir);
        }

        JavaParser javaParser = new JavaParser();
        List<ClassAnalysisInfo> classInfos = new ArrayList<>();

        int totalBranches = 0;
        int totalBoundaryClues = 0;
        int totalMethods = 0;

        try (Stream<Path> paths = Files.walk(sourceDir)) {
            List<Path> javaFiles = paths.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());

            for (Path javaFile : javaFiles) {
                ParseResult<CompilationUnit> parseResult = javaParser.parse(javaFile);
                if (parseResult.isSuccessful() && parseResult.getResult().isPresent()) {
                    CompilationUnit cu = parseResult.getResult().get();
                    String pkg = cu.getPackageDeclaration().map(p -> p.getName().asString()).orElse("");
                    List<String> imports = cu.getImports().stream().map(i -> i.getName().asString()).collect(Collectors.toList());

                    for (ClassOrInterfaceDeclaration cid : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                        if (cid.isInterface()) continue;

                        ClassAnalysisInfo cInfo = new ClassAnalysisInfo();
                        cInfo.setPackageName(pkg);
                        cInfo.setClassName(cid.getNameAsString());
                        cInfo.setFullQualifiedName(pkg.isEmpty() ? cid.getNameAsString() : pkg + "." + cid.getNameAsString());
                        cInfo.setFilePath(rootDir.relativize(javaFile).toString().replace("\\", "/"));
                        cInfo.setImports(imports);

                        for (MethodDeclaration md : cid.getMethods()) {
                            // Focus on public and package-private testable methods
                            if (md.isPrivate()) continue;

                            MethodAnalysisInfo mInfo = analyzeMethod(md, cInfo.getClassName());
                            cInfo.getMethods().add(mInfo);

                            totalMethods++;
                            totalBranches += mInfo.getBranches().size();
                            totalBoundaryClues += mInfo.getBoundaryClues().size();
                        }
                        classInfos.add(cInfo);
                    }
                }
            }
        }

        // Persist AnalysisRun & MethodAnalysis
        AnalysisRun run = new AnalysisRun(projectId, 1, "JavaParser AST static analysis completed");
        run.setTotalClasses(classInfos.size());
        run.setTotalMethods(totalMethods);
        run.setTotalBranches(totalBranches);
        run.setTotalBoundaryClues(totalBoundaryClues);
        run = analysisRunRepository.save(run);

        for (ClassAnalysisInfo cInfo : classInfos) {
            for (MethodAnalysisInfo mInfo : cInfo.getMethods()) {
                MethodAnalysis ma = new MethodAnalysis();
                ma.setAnalysisRunId(run.getId());
                ma.setClassName(cInfo.getFullQualifiedName());
                ma.setMethodName(mInfo.getMethodName());
                ma.setSignature(mInfo.getSignature());
                ma.setReturnType(mInfo.getReturnType());
                ma.setBranchCount(mInfo.getBranches().size());
                ma.setLoopCount(mInfo.getLoops().size());
                ma.setCyclomaticComplexity(mInfo.getCyclomaticComplexity());
                ma.setExceptionSummary(String.join(", ", mInfo.getExceptions()));
                ma.setBoundaryClues(objectMapper.writeValueAsString(mInfo.getBoundaryClues()));
                ma.setParametersJson(objectMapper.writeValueAsString(mInfo.getParameters()));
                ma.setSourceCode(mInfo.getSourceCode());
                methodAnalysisRepository.save(ma);
            }
        }

        project.setStatus("ANALYZED");
        projectRepository.save(project);

        AnalysisResult result = new AnalysisResult();
        result.setProjectId(projectId);
        result.setTotalClasses(classInfos.size());
        result.setTotalMethods(totalMethods);
        result.setTotalBranches(totalBranches);
        result.setTotalBoundaryClues(totalBoundaryClues);
        result.setClasses(classInfos);
        return result;
    }

    private MethodAnalysisInfo analyzeMethod(MethodDeclaration md, String className) {
        MethodAnalysisInfo info = new MethodAnalysisInfo();
        info.setClassName(className);
        info.setMethodName(md.getNameAsString());
        info.setSignature(md.getDeclarationAsString(false, true, true));
        info.setReturnType(md.getTypeAsString());
        info.setSourceCode(md.toString());

        for (Parameter p : md.getParameters()) {
            info.getParameters().add(p.getTypeAsString() + " " + p.getNameAsString());
        }

        // 1. Analyze Branches (If, Switch, Ternary)
        int branches = 0;
        for (IfStmt ifStmt : md.findAll(IfStmt.class)) {
            branches++;
            int line = ifStmt.getBegin().map(b -> b.line).orElse(0);
            info.getBranches().add(new BranchConditionInfo("IF", ifStmt.getCondition().toString(), line));
            if (ifStmt.hasElseBranch() && !(ifStmt.getElseStmt().orElse(null) instanceof IfStmt)) {
                branches++;
                int elseLine = ifStmt.getElseStmt().flatMap(s -> s.getBegin().map(b -> b.line)).orElse(line);
                info.getBranches().add(new BranchConditionInfo("ELSE", "negation of (" + ifStmt.getCondition() + ")", elseLine));
            }
        }

        for (SwitchEntry se : md.findAll(SwitchEntry.class)) {
            if (!se.getLabels().isEmpty()) {
                branches++;
                int line = se.getBegin().map(b -> b.line).orElse(0);
                info.getBranches().add(new BranchConditionInfo("SWITCH_CASE", se.getLabels().toString(), line));
            }
        }

        for (ConditionalExpr ce : md.findAll(ConditionalExpr.class)) {
            branches++;
            int line = ce.getBegin().map(b -> b.line).orElse(0);
            info.getBranches().add(new BranchConditionInfo("TERNARY", ce.getCondition().toString(), line));
        }

        // 2. Loops
        int loops = 0;
        for (ForStmt fs : md.findAll(ForStmt.class)) {
            loops++;
            info.getLoops().add("FOR (" + fs.getCompare().map(Object::toString).orElse("") + ")");
        }
        for (ForEachStmt fes : md.findAll(ForEachStmt.class)) {
            loops++;
            info.getLoops().add("FOREACH (" + fes.getVariable() + " : " + fes.getIterable() + ")");
        }
        for (WhileStmt ws : md.findAll(WhileStmt.class)) {
            loops++;
            info.getLoops().add("WHILE (" + ws.getCondition() + ")");
        }
        for (DoStmt ds : md.findAll(DoStmt.class)) {
            loops++;
            info.getLoops().add("DO_WHILE (" + ds.getCondition() + ")");
        }

        // 3. Exceptions
        for (ThrowStmt ts : md.findAll(ThrowStmt.class)) {
            info.getExceptions().add("Throws: " + ts.getExpression().toString());
        }
        for (CatchClause cc : md.findAll(CatchClause.class)) {
            info.getExceptions().add("Catches: " + cc.getParameter().getTypeAsString());
        }

        // 4. Boundary clues & Comparisons
        for (BinaryExpr be : md.findAll(BinaryExpr.class)) {
            String op = be.getOperator().asString();
            if (op.matches("==|!=|<|<=|>|>=")) {
                int line = be.getBegin().map(b -> b.line).orElse(0);
                String left = be.getLeft().toString();
                String right = be.getRight().toString();
                String target = "Test values at, just below, and just above boundary: " + right;
                info.getBoundaryClues().add(new BoundaryClueInfo(be.toString(), op, right, line, target));
            }
        }

        // Detect null checks
        for (BinaryExpr be : md.findAll(BinaryExpr.class)) {
            if ((be.getRight() instanceof NullLiteralExpr) || (be.getLeft() instanceof NullLiteralExpr)) {
                int line = be.getBegin().map(b -> b.line).orElse(0);
                info.getBoundaryClues().add(new BoundaryClueInfo(be.toString(), be.getOperator().asString(), "null", line, "Test null and non-null input"));
            }
        }

        info.setCyclomaticComplexity(1 + branches + loops);
        return info;
    }
}
