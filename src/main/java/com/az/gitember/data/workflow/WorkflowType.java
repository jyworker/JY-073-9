package com.az.gitember.data.workflow;

public enum WorkflowType {

    NONE("None", "No enforced workflow", false),
    GIT_FLOW("GitFlow", "Classic GitFlow with master/develop/feature/release/hotfix branches", true),
    GITHUB_FLOW("GitHub Flow", "Simple feature-branch workflow with pull requests to main", true),
    TRUNK_BASED("Trunk-Based", "Direct commits to trunk with short-lived feature branches", true),
    CUSTOM("Custom", "User-defined workflow template", true);

    private final String displayName;
    private final String description;
    private final boolean selectable;

    WorkflowType(String displayName, String description, boolean selectable) {
        this.displayName = displayName;
        this.description = description;
        this.selectable = selectable;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSelectable() {
        return selectable;
    }
}
