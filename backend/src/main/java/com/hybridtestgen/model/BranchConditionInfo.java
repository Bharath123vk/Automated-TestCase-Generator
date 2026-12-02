package com.hybridtestgen.model;

public class BranchConditionInfo {
    private String type; // IF, ELSE_IF, SWITCH_CASE, TERNARY
    private String condition;
    private int lineNumber;

    public BranchConditionInfo() {}

    public BranchConditionInfo(String type, String condition, int lineNumber) {
        this.type = type;
        this.condition = condition;
        this.lineNumber = lineNumber;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
}
