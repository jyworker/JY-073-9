package com.az.gitember.data.workflow;

import java.util.List;

public class NoneWorkflow extends WorkflowTemplate {

    public NoneWorkflow() {
        super(WorkflowType.NONE);
    }

    @Override
    protected void initializeRules() {
    }

    @Override
    public String getDefaultBaseBranchForFeature() {
        return "main";
    }

    @Override
    public String getDefaultBaseBranchForRelease() {
        return "main";
    }

    @Override
    public String getDefaultBaseBranchForHotfix() {
        return "main";
    }

    @Override
    public String getProductionBranch() {
        return "main";
    }

    @Override
    public String getDevelopmentBranch() {
        return "main";
    }

    @Override
    public List<WorkflowViolation> validateBranchCreate(String branchName, String parentBranchName) {
        return List.of();
    }

    @Override
    public List<WorkflowViolation> validateCommit(String branchName, String commitMessage) {
        return List.of();
    }

    @Override
    public List<WorkflowViolation> validateMerge(String sourceBranch, String targetBranch) {
        return List.of();
    }

    @Override
    public List<WorkflowViolation> validatePullRequest(String sourceBranch, String targetBranch) {
        return List.of();
    }

    @Override
    public BranchType classifyBranch(String branchName) {
        return BranchType.UNKNOWN;
    }
}
