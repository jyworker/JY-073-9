package com.az.gitember.data.workflow;

public enum ViolationSeverity {

    INFO("Info", "Informational suggestion"),
    WARNING("Warning", "Potential workflow violation"),
    ERROR("Error", "Clear workflow violation");

    private final String displayName;
    private final String description;

    ViolationSeverity(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
