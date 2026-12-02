package com.hybridtestgen.model;

public class MutantDetail {
    private String mutatedClass;
    private String mutatedMethod;
    private int lineNumber;
    private String mutator;
    private String status; // KILLED, SURVIVED, NO_COVERAGE, TIMED_OUT, MEMORY_ERROR
    private String killingTest;
    private String description;

    public MutantDetail() {}

    public MutantDetail(String mutatedClass, String mutatedMethod, int lineNumber, String mutator, String status, String killingTest, String description) {
        this.mutatedClass = mutatedClass;
        this.mutatedMethod = mutatedMethod;
        this.lineNumber = lineNumber;
        this.mutator = mutator;
        this.status = status;
        this.killingTest = killingTest;
        this.description = description;
    }

    public String getMutatedClass() { return mutatedClass; }
    public void setMutatedClass(String mutatedClass) { this.mutatedClass = mutatedClass; }

    public String getMutatedMethod() { return mutatedMethod; }
    public void setMutatedMethod(String mutatedMethod) { this.mutatedMethod = mutatedMethod; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getMutator() { return mutator; }
    public void setMutator(String mutator) { this.mutator = mutator; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKillingTest() { return killingTest; }
    public void setKillingTest(String killingTest) { this.killingTest = killingTest; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
