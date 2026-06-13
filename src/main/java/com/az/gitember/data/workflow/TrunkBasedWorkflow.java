package com.az.gitember.data.workflow;

import java.util.List;

public class TrunkBasedWorkflow extends WorkflowTemplate {

    public static final String TRUNK_BRANCH = "main";
    public static final String MASTER_BRANCH = "master";

    public TrunkBasedWorkflow() {
        super(WorkflowType.TRUNK_BASED);
    }

    @Override
    protected void initializeRules() {
        branchRules.add(new BranchRule(
                BranchType.MAIN,
                "^(main|master|trunk)$",
                "main",
                List.of(BranchType.FEATURE, BranchType.HOTFIX),
                true,
                false,
                "Trunk branch - can receive direct commits or merges from short-lived feature branches"
        ));

        branchRules.add(new BranchRule(
                BranchType.MASTER,
                "^(main|master|trunk)$",
                "master",
                List.of(BranchType.FEATURE, BranchType.HOTFIX),
                true,
                false,
                "Trunk branch (legacy name)"
        ));

        branchRules.add(new BranchRule(
                BranchType.FEATURE,
                "^(feature/|feat/|topic/).*$",
                "feature/add-payment",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Short-lived feature branch - should be merged back quickly (hours/days)"
        ));

        branchRules.add(new BranchRule(
                BranchType.HOTFIX,
                "^(hotfix/|fix/).*$",
                "hotfix/critical-bug",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Short-lived hotfix branch for production issues"
        ));
    }

    @Override
    public String getDefaultBaseBranchForFeature() {
        return TRUNK_BRANCH;
    }

    @Override
    public String getDefaultBaseBranchForRelease() {
        return TRUNK_BRANCH;
    }

    @Override
    public String getDefaultBaseBranchForHotfix() {
        return TRUNK_BRANCH;
    }

    @Override
    public String getProductionBranch() {
        return TRUNK_BRANCH;
    }

    @Override
    public String getDevelopmentBranch() {
        return TRUNK_BRANCH;
    }

    @Override
    public List<WorkflowViolation> validateCommit(String branchName, String commitMessage) {
        List<WorkflowViolation> violations = super.validateCommit(branchName, commitMessage);

        BranchType branchType = classifyBranch(branchName);
        if (branchType == BranchType.MAIN || branchType == BranchType.MASTER) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "trunk-direct-commit",
                    "Direct commits to trunk are allowed in Trunk-Based Development",
                    "Ensure commits are small, atomic, and don't break the build"
            ));
        }

        return violations;
    }

    @Override
    protected void validateMergeDirection(BranchType sourceType, BranchType targetType,
                                          String sourceBranch, String targetBranch,
                                          List<WorkflowViolation> violations) {
        if (targetType != BranchType.MAIN && targetType != BranchType.MASTER
                && sourceType != BranchType.MAIN && sourceType != BranchType.MASTER) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.WARNING,
                    "side-branch-merge",
                    "Trunk-Based Development favors merging to/from the trunk",
                    "Consider merging directly to '" + TRUNK_BRANCH + "' instead"
            ));
        }
    }

    @Override
    public List<WorkflowViolation> validateBranchCreate(String branchName, String parentBranchName) {
        List<WorkflowViolation> violations = super.validateBranchCreate(branchName, parentBranchName);

        BranchType branchType = classifyBranch(branchName);
        if (branchType == BranchType.FEATURE) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "short-lived-branch",
                    "In Trunk-Based Development, feature branches should be short-lived",
                    "Aim to merge within hours or a few days at most. Use feature flags for incomplete features."
            ));
        }

        return violations;
    }
}
