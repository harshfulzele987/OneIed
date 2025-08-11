package com.oneIed.Entity;

public enum Severity {
    WARNING("WARNING"),
    INFO("INFO"),
    CRITICAL("CRITICAL");

    private String value = "";

    private Severity(String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
