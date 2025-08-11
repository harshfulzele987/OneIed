package com.oneIed.Entity;

public class Issue {
    private String tools;
    private String rule;
    private String message;
    private Severity severity;
    private Integer lineNumer;

    public Integer getLineNumer() {
        return lineNumer;
    }

    public void setLineNumer(Integer lineNumer) {
        this.lineNumer = lineNumer;
    }

    public String getTools() {
        return tools;
    }

    public void setTools(String tools) {
        this.tools = tools;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRule() {
        return rule;
    }

    public void setRule(String rule) {
        this.rule = rule;
    }
}
