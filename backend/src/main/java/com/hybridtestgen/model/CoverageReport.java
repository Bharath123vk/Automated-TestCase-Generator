package com.hybridtestgen.model;

import java.util.ArrayList;
import java.util.List;

public class CoverageReport {
    private int coveredLines;
    private int totalLines;
    private double lineCoveragePercentage;

    private int coveredBranches;
    private int totalBranches;
    private double branchCoveragePercentage;

    private int coveredInstructions;
    private int totalInstructions;

    private List<ClassCoverage> classCoverages = new ArrayList<>();
    private List<String> uncoveredBranchDescriptions = new ArrayList<>();

    public CoverageReport() {}

    public static class ClassCoverage {
        private String className;
        private double lineCoverage;
        private double branchCoverage;
        private int missedBranches;
        private int coveredBranches;

        public ClassCoverage() {}

        public ClassCoverage(String className, double lineCoverage, double branchCoverage, int missedBranches, int coveredBranches) {
            this.className = className;
            this.lineCoverage = lineCoverage;
            this.branchCoverage = branchCoverage;
            this.missedBranches = missedBranches;
            this.coveredBranches = coveredBranches;
        }

        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        public double getLineCoverage() { return lineCoverage; }
        public void setLineCoverage(double lineCoverage) { this.lineCoverage = lineCoverage; }
        public double getBranchCoverage() { return branchCoverage; }
        public void setBranchCoverage(double branchCoverage) { this.branchCoverage = branchCoverage; }
        public int getMissedBranches() { return missedBranches; }
        public void setMissedBranches(int missedBranches) { this.missedBranches = missedBranches; }
        public int getCoveredBranches() { return coveredBranches; }
        public void setCoveredBranches(int coveredBranches) { this.coveredBranches = coveredBranches; }
    }

    public int getCoveredLines() { return coveredLines; }
    public void setCoveredLines(int coveredLines) { this.coveredLines = coveredLines; }

    public int getTotalLines() { return totalLines; }
    public void setTotalLines(int totalLines) { this.totalLines = totalLines; }

    public double getLineCoveragePercentage() { return lineCoveragePercentage; }
    public void setLineCoveragePercentage(double lineCoveragePercentage) { this.lineCoveragePercentage = lineCoveragePercentage; }

    public int getCoveredBranches() { return coveredBranches; }
    public void setCoveredBranches(int coveredBranches) { this.coveredBranches = coveredBranches; }

    public int getTotalBranches() { return totalBranches; }
    public void setTotalBranches(int totalBranches) { this.totalBranches = totalBranches; }

    public double getBranchCoveragePercentage() { return branchCoveragePercentage; }
    public void setBranchCoveragePercentage(double branchCoveragePercentage) { this.branchCoveragePercentage = branchCoveragePercentage; }

    public int getCoveredInstructions() { return coveredInstructions; }
    public void setCoveredInstructions(int coveredInstructions) { this.coveredInstructions = coveredInstructions; }

    public int getTotalInstructions() { return totalInstructions; }
    public void setTotalInstructions(int totalInstructions) { this.totalInstructions = totalInstructions; }

    public List<ClassCoverage> getClassCoverages() { return classCoverages; }
    public void setClassCoverages(List<ClassCoverage> classCoverages) { this.classCoverages = classCoverages; }

    public List<String> getUncoveredBranchDescriptions() { return uncoveredBranchDescriptions; }
    public void setUncoveredBranchDescriptions(List<String> uncoveredBranchDescriptions) { this.uncoveredBranchDescriptions = uncoveredBranchDescriptions; }
}
