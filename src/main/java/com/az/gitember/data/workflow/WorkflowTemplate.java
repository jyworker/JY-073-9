package com.az.gitember.data.workflow;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class WorkflowTemplate {

    protected final WorkflowType workflowType;
    protected final List<BranchRule> branchRules;

    protected WorkflowTemplate(WorkflowType workflowType) {
        this.workflowType = workflowType;
        this.branchRules = new ArrayList<>();
        initializeRules();
    }

    protected abstract void initializeRules();

    public WorkflowType getWorkflowType() {
        return workflowType;
    }

    public List<BranchRule> getBranchRules() {
        return new ArrayList<>(branchRules);
    }

    public Optional<BranchRule> getRuleForBranch(String branchName) {
        return branchRules.stream()
                .filter(rule -> rule.matchesName(branchName))
                .findFirst();
    }

    public BranchType classifyBranch(String branchName) {
        return getRuleForBranch(branchName)
                .map(BranchRule::getBranchType)
                .orElse(BranchType.UNKNOWN);
    }

    public List<BranchType> getLongLivedBranchTypes() {
        return branchRules.stream()
                .map(BranchRule::getBranchType)
                .filter(BranchType::isLongLived)
                .toList();
    }

    public abstract String getDefaultBaseBranchForFeature();

    public abstract String getDefaultBaseBranchForRelease();

    public abstract String getDefaultBaseBranchForHotfix();

    public abstract String getProductionBranch();

    public abstract String getDevelopmentBranch();

    public List<WorkflowViolation> validateBranchCreate(String branchName, String parentBranchName) {
        List<WorkflowViolation> violations = new ArrayList<>();

        BranchType branchType = classifyBranch(branchName);
        if (branchType == BranchType.UNKNOWN) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.WARNING,
                    "branch-naming",
                    "Branch name '" + branchName + "' does not follow " + workflowType.getDisplayName() + " naming conventions",
                    "Consider using a recognized branch prefix (e.g., feature/, release/, hotfix/)"
            ));
            return violations;
        }

        Optional<BranchRule> branchRuleOpt = getRuleForBranch(branchName);
        if (branchRuleOpt.isPresent()) {
            BranchRule branchRule = branchRuleOpt.get();
            BranchType parentType = classifyBranch(parentBranchName);

            if (!branchRule.isParentAllowed(parentType)) {
                violations.add(new WorkflowViolation(
                        ViolationSeverity.ERROR,
                        "invalid-parent-branch",
                        "A " + branchType.getName() + " branch should not be created from " + parentType.getName(),
                        "Recommended parent: " + formatAllowedParents(branchRule)
                ));
            }
        }

        return violations;
    }

    public List<WorkflowViolation> validateCommit(String branchName, String commitMessage) {
        List<WorkflowViolation> violations = new ArrayList<>();

        Optional<BranchRule> branchRuleOpt = getRuleForBranch(branchName);
        if (branchRuleOpt.isPresent()) {
            BranchRule branchRule = branchRuleOpt.get();
            if (!branchRule.isAllowsDirectCommits()) {
                violations.add(new WorkflowViolation(
                        ViolationSeverity.WARNING,
                        "direct-commit-not-allowed",
                        "Direct commits to '" + branchName + "' are not recommended in " +
                                workflowType.getDisplayName(),
                        "Use a feature branch and pull request instead"
                ));
            }
        }

        if (commitMessage == null || commitMessage.isBlank()) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.ERROR,
                    "empty-commit-message",
                    "Commit message cannot be empty",
                    "Provide a descriptive commit message"
            ));
        }

        return violations;
    }

    public List<WorkflowViolation> validateMerge(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = new ArrayList<>();

        BranchType sourceType = classifyBranch(sourceBranch);
        BranchType targetType = classifyBranch(targetBranch);

        validateMergeDirection(sourceType, targetType, sourceBranch, targetBranch, violations);

        return violations;
    }

    protected void validateMergeDirection(BranchType sourceType, BranchType targetType,
                                          String sourceBranch, String targetBranch,
                                          List<WorkflowViolation> violations) {
    }

    public List<WorkflowViolation> validatePullRequest(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = new ArrayList<>();

        Optional<BranchRule> targetRuleOpt = getRuleForBranch(targetBranch);
        if (targetRuleOpt.isPresent() && !targetRuleOpt.get().isRequiresPullRequest()) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "pr-not-required",
                    "Pull requests to '" + targetBranch + "' are not strictly required in " +
                            workflowType.getDisplayName()
            ));
        }

        BranchType sourceType = classifyBranch(sourceBranch);
        BranchType targetType = classifyBranch(targetBranch);
        validateMergeDirection(sourceType, targetType, sourceBranch, targetBranch, violations);

        return violations;
    }

    public List<WorkflowViolation> validateRebase(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = new ArrayList<>();

        BranchType sourceType = classifyBranch(sourceBranch);
        BranchType targetType = classifyBranch(targetBranch);

        if (targetType == BranchType.MAIN || targetType == BranchType.MASTER) {
            if (sourceType != BranchType.FEATURE && sourceType != BranchType.HOTFIX
                    && sourceType != BranchType.BUGFIX && sourceType != BranchType.RELEASE) {
                violations.add(new WorkflowViolation(
                        ViolationSeverity.WARNING,
                        "unusual-rebase-target",
                        "Rebasing onto '" + targetBranch + "' from a non-feature branch is unusual",
                        "Consider if a merge is more appropriate than a rebase in this situation"
                ));
            }
        }

        if (sourceType == BranchType.DEVELOP || sourceType == BranchType.MAIN
                || sourceType == BranchType.MASTER) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.ERROR,
                    "rebase-long-lived-branch",
                    "Rebasing long-lived branch '" + sourceBranch + "' rewrites public history",
                    "Avoid rebasing branches that are shared with other developers. Use merge instead."
            ));
        }

        return violations;
    }

    private String formatAllowedParents(BranchRule rule) {
        List<BranchType> parents = rule.getAllowedParentTypes();
        if (parents.isEmpty()) {
            return "none";
        }
        return String.join(", ", parents.stream()
                .map(BranchType::getName)
                .toList());
    }
}
