package com.az.gitember.data.workflow;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class BranchRule {

    private final BranchType branchType;
    private final Pattern namingPattern;
    private final String namingExample;
    private final List<BranchType> allowedParentTypes;
    private final boolean allowsDirectCommits;
    private final boolean requiresPullRequest;
    private final String description;

    public BranchRule(BranchType branchType, String namingRegex, String namingExample,
                      List<BranchType> allowedParentTypes, boolean allowsDirectCommits,
                      boolean requiresPullRequest, String description) {
        this.branchType = branchType;
        this.namingPattern = Pattern.compile(namingRegex);
        this.namingExample = namingExample;
        this.allowedParentTypes = new ArrayList<>(allowedParentTypes);
        this.allowsDirectCommits = allowsDirectCommits;
        this.requiresPullRequest = requiresPullRequest;
        this.description = description;
    }

    public boolean matchesName(String branchName) {
        return namingPattern.matcher(branchName).matches();
    }

    public boolean isParentAllowed(BranchType parentType) {
        return allowedParentTypes.contains(parentType);
    }

    public BranchType getBranchType() {
        return branchType;
    }

    public Pattern getNamingPattern() {
        return namingPattern;
    }

    public String getNamingExample() {
        return namingExample;
    }

    public List<BranchType> getAllowedParentTypes() {
        return new ArrayList<>(allowedParentTypes);
    }

    public boolean isAllowsDirectCommits() {
        return allowsDirectCommits;
    }

    public boolean isRequiresPullRequest() {
        return requiresPullRequest;
    }

    public String getDescription() {
        return description;
    }
}
