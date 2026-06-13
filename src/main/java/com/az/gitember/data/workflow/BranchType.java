package com.az.gitember.data.workflow;

public enum BranchType {

    MAIN("main", "Main production branch", true),
    MASTER("master", "Master production branch (legacy)", true),
    DEVELOP("develop", "Development integration branch", true),
    FEATURE("feature", "Feature development branch", false),
    RELEASE("release", "Release preparation branch", false),
    HOTFIX("hotfix", "Hotfix branch for production issues", false),
    SUPPORT("support", "Long-term support branch", false),
    BUGFIX("bugfix", "Bugfix branch", false),
    UNKNOWN("unknown", "Unknown branch type", false);

    private final String name;
    private final String description;
    private final boolean isLongLived;

    BranchType(String name, String description, boolean isLongLived) {
        this.name = name;
        this.description = description;
        this.isLongLived = isLongLived;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isLongLived() {
        return isLongLived;
    }
}
