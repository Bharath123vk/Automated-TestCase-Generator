package com.hybridtestgen.model;

import java.util.ArrayList;
import java.util.List;

public class MutationReport {
    private int totalMutants;
    private int killedMutants;
    private int survivedMutants;
    private int noCoverageMutants;
    private double mutationScore;
    private List<MutantDetail> mutants = new ArrayList<>();
    private List<String> survivingMutantSuggestions = new ArrayList<>();

    public MutationReport() {}

    public int getTotalMutants() { return totalMutants; }
    public void setTotalMutants(int totalMutants) { this.totalMutants = totalMutants; }

    public int getKilledMutants() { return killedMutants; }
    public void setKilledMutants(int killedMutants) { this.killedMutants = killedMutants; }

    public int getSurvivedMutants() { return survivedMutants; }
    public void setSurvivedMutants(int survivedMutants) { this.survivedMutants = survivedMutants; }

    public int getNoCoverageMutants() { return noCoverageMutants; }
    public void setNoCoverageMutants(int noCoverageMutants) { this.noCoverageMutants = noCoverageMutants; }

    public double getMutationScore() { return mutationScore; }
    public void setMutationScore(double mutationScore) { this.mutationScore = mutationScore; }

    public List<MutantDetail> getMutants() { return mutants; }
    public void setMutants(List<MutantDetail> mutants) { this.mutants = mutants; }

    public List<String> getSurvivingMutantSuggestions() { return survivingMutantSuggestions; }
    public void setSurvivingMutantSuggestions(List<String> survivingMutantSuggestions) { this.survivingMutantSuggestions = survivingMutantSuggestions; }
}
