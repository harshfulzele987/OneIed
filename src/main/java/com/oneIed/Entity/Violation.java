package com.oneIed.Entity;

import java.util.List;

public class Violation {
    private String fileName;
    private String lineNumber;

    private List<Issue> issueList;



    public String getFileName(String name) {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getLineNumber(Integer lineNumer) {
        return lineNumber;
    }

    public void setLineNumber(String lineNumber) {
        this.lineNumber = lineNumber;
    }

    public List<Issue> getIssueList() {
        return issueList;
    }

    public void setIssueList(List<Issue> issueList) {
        this.issueList = issueList;
    }
}
