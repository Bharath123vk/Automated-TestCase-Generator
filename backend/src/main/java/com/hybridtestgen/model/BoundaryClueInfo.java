package com.hybridtestgen.model;

public class BoundaryClueInfo {
    private String expression;
    private String operator;
    private String boundaryValue;
    private int lineNumber;
    private String suggestedTestTarget;

    public BoundaryClueInfo() {}

    public BoundaryClueInfo(String expression, String operator, String boundaryValue, int lineNumber, String suggestedTestTarget) {
        this.expression = expression;
        this.operator = operator;
        this.boundaryValue = boundaryValue;
        this.lineNumber = lineNumber;
        this.suggestedTestTarget = suggestedTestTarget;
    }

    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public String getBoundaryValue() { return boundaryValue; }
    public void setBoundaryValue(String boundaryValue) { this.boundaryValue = boundaryValue; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getSuggestedTestTarget() { return suggestedTestTarget; }
    public void setSuggestedTestTarget(String suggestedTestTarget) { this.suggestedTestTarget = suggestedTestTarget; }
}
