package com.az.gitember.data.workflow;

import java.util.List;

public class GitFlowWorkflow extends WorkflowTemplate {

    public static final String MAIN_BRANCH = "main";
    public static final String MASTER_BRANCH = "master";
    public static final String DEVELOP_BRANCH = "develop";

    public GitFlowWorkflow() {
        super(WorkflowType.GIT_FLOW);
    }

    @Override
    protected void initializeRules() {
        branchRules.add(new BranchRule(
                BranchType.MAIN,
                "^(main|master)$",
                "main",
                List.of(BranchType.RELEASE, BranchType.HOTFIX),
                false,
                true,
                "Production branch - receives merges only from release and hotfix branches"
        ));

        branchRules.add(new BranchRule(
                BranchType.MASTER,
                "^(main|master)$",
                "master",
                List.of(BranchType.RELEASE, BranchType.HOTFIX),
                false,
                true,
                "Production branch (legacy name) - receives merges only from release and hotfix branches"
        ));

        branchRules.add(new BranchRule(
                BranchType.DEVELOP,
                "^develop$",
                "develop",
                List.of(BranchType.FEATURE, BranchType.RELEASE, BranchType.HOTFIX),
                false,
                true,
                "Development integration branch - receives merges from feature branches"
        ));

        branchRules.add(new BranchRule(
                BranchType.FEATURE,
                "^feature/.*$",
                "feature/user-authentication",
                List.of(BranchType.DEVELOP),
                true,
                false,
                "Feature development branch - created from develop, merged back via PR"
        ));

        branchRules.add(new BranchRule(
                BranchType.RELEASE,
                "^release/.*$",
                "release/1.2.0",
                List.of(BranchType.DEVELOP),
                true,
                false,
                "Release preparation branch - created from develop, merged to main and develop"
        ));

        branchRules.add(new BranchRule(
                BranchType.HOTFIX,
                "^hotfix/.*$",
                "hotfix/critical-login-bug",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Hotfix branch for production issues - created from main, merged to main and develop"
        ));

        branchRules.add(new BranchRule(
                BranchType.SUPPORT,
                "^support/.*$",
                "support/1.0.x",
                List.of(BranchType.MAIN, BranchType.MASTER),
                true,
                false,
                "Long-term support branch for older versions"
        ));
    }

    @Override
    public String getDefaultBaseBranchForFeature() {
        return DEVELOP_BRANCH;
    }

    @Override
    public String getDefaultBaseBranchForRelease() {
        return DEVELOP_BRANCH;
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
        return DEVELOP_BRANCH;
    }

    @Override
    protected void validateMergeDirection(BranchType sourceType, BranchType targetType,
                                          String sourceBranch, String targetBranch,
                                          List<WorkflowViolation> violations) {
        if (sourceType == BranchType.FEATURE && targetType != BranchType.DEVELOP) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.ERROR,
                    "invalid-merge-feature",
                    "Feature branches should only be merged into develop",
                    "Merge '" + sourceBranch + "' into 'develop' first, then promote via release branch"
            ));
        }

        if (sourceType == BranchType.RELEASE) {
            if (targetType != BranchType.MAIN && targetType != BranchType.MASTER && targetType != BranchType.DEVELOP) {
                violations.add(new WorkflowViolation(
                        ViolationSeverity.WARNING,
                        "unusual-merge-release",
                        "Release branches typically merge into main/master and develop",
                        "Consider merging release into both production and develop branches"
                ));
            }
        }

        if (sourceType == BranchType.HOTFIX) {
            if (targetType != BranchType.MAIN && targetType != BranchType.MASTER && targetType != BranchType.DEVELOP) {
                violations.add(new WorkflowViolation(
                        ViolationSeverity.WARNING,
                        "unusual-merge-hotfix",
                        "Hotfix branches should be merged into both main/master and develop",
                        "Ensure hotfix is applied to both production and development lines"
                ));
            }
        }

        if (targetType == BranchType.DEVELOP && sourceType == BranchType.MAIN) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.ERROR,
                    "invalid-merge-main-to-develop",
                    "Main should not be merged directly into develop",
                    "Use release or hotfix branches to propagate changes from main to develop"
            ));
        }
    }
}
