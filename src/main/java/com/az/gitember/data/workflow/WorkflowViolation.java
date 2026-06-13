package com.az.gitember.data.workflow;

public class WorkflowViolation {

    private final ViolationSeverity severity;
    private final String ruleName;
    private final String message;
    private final String suggestion;

    public WorkflowViolation(ViolationSeverity severity, String ruleName, String message, String suggestion) {
        this.severity = severity;
        this.ruleName = ruleName;
        this.message = message;
        this.suggestion = suggestion;
    }

    public WorkflowViolation(ViolationSeverity severity, String ruleName, String message) {
        this(severity, ruleName, message, null);
    }

    public ViolationSeverity getSeverity() {
        return severity;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getMessage() {
        return message;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public boolean hasSuggestion() {
        return suggestion != null && !suggestion.isBlank();
    }

    @Override
    public String toString() {
        return "[" + severity.getDisplayName() + "] " + ruleName + ": " + message;
    }
}
