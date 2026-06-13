package com.az.gitember.data.workflow;

import java.util.List;

public class GitHubFlowWorkflow extends WorkflowTemplate {

    public static final String MAIN_BRANCH = "main";
    public static final String MASTER_BRANCH = "master";

    public GitHubFlowWorkflow() {
        super(WorkflowType.GITHUB_FLOW);
    }

    @Override
    protected void initializeRules() {
        branchRules.add(new BranchRule(
                BranchType.MAIN,
                "^(main|master)$",
                "main",
                List.of(BranchType.FEATURE, BranchType.HOTFIX, BranchType.BUGFIX),
                false,
                true,
                "Production branch - all changes come through pull requests"
        ));

        branchRules.add(new BranchRule(
                BranchType.MASTER,
                "^(main|master)$",
                "master",
                List.of(BranchType.FEATURE, BranchType.HOTFIX, BranchType.BUGFIX),
                false,
                true,
                "Production branch (legacy name) - all changes come through pull requests"
        ));

        branchRules.add(new BranchRule(
                BranchType.FEATURE,
                "^(feature/|feat/).*$",
                "feature/user-authentication",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Feature branch - created from main, merged back via pull request"
        ));

        branchRules.add(new BranchRule(
                BranchType.HOTFIX,
                "^(hotfix/|fix/).*$",
                "hotfix/critical-login-bug",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Hotfix branch - created from main, merged back via pull request"
        ));

        branchRules.add(new BranchRule(
                BranchType.BUGFIX,
                "^(bugfix/|bug/).*$",
                "bugfix/login-error",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Bugfix branch - created from main, merged back via pull request"
        ));
    }

    @Override
    public String getDefaultBaseBranchForFeature() {
        return MAIN_BRANCH;
    }

    @Override
    public String getDefaultBaseBranchForRelease() {
        return MAIN_BRANCH;
    }

    @Override
    public String getDefaultBaseBranchForHotfix() {
        return MAIN_BRANCH;
    }

    @Override
    public String getProductionBranch() {
        return MAIN_BRANCH;
    }

    @Override
    public String getDevelopmentBranch() {
        return MAIN_BRANCH;
    }

    @Override
    protected void validateMergeDirection(BranchType sourceType, BranchType targetType,
                                          String sourceBranch, String targetBranch,
                                          List<WorkflowViolation> violations) {
        if (targetType != BranchType.MAIN && targetType != BranchType.MASTER
                && sourceType != BranchType.MAIN && sourceType != BranchType.MASTER) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "non-main-merge",
                    "In GitHub Flow, most merges target the main branch",
                    "Consider if '" + targetBranch + "' is the right merge target"
            ));
        }

        if (sourceType == BranchType.MAIN || sourceType == BranchType.MASTER) {
            if (targetType != BranchType.FEATURE && targetType != BranchType.HOTFIX && targetType != BranchType.BUGFIX) {
                violations.add(new WorkflowViolation(
                        ViolationSeverity.WARNING,
                        "main-merge-down",
                        "Merging main into non-feature branches is unusual in GitHub Flow",
                        "Typically, feature branches are rebased on top of main rather than merged"
                ));
            }
        }
    }

    @Override
    public List<WorkflowViolation> validatePullRequest(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = super.validatePullRequest(sourceBranch, targetBranch);

        BranchType targetType = classifyBranch(targetBranch);
        if (targetType == BranchType.MAIN || targetType == BranchType.MASTER) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "pr-required",
                    "GitHub Flow requires pull requests for all changes to main",
                    "Ensure your PR has proper review and CI checks"
            ));
        }

        return violations;
    }
}
