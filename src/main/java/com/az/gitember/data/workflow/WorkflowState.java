package com.az.gitember.data.workflow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkflowState {

    private String currentBranch;
    private BranchType currentBranchType;
    private String productionBranch;
    private String developmentBranch;
    private final Map<BranchType, List<String>> branchesByType = new HashMap<>();
    private final List<WorkflowViolation> currentViolations = new ArrayList<>();
    private final List<String> nextSuggestedActions = new ArrayList<>();
    private WorkflowType workflowType;
    private int activeFeatureBranches;
    private int activeReleaseBranches;
    private int activeHotfixBranches;
    private boolean hasUncommittedChanges;
    private int aheadBy;
    private int behindBy;

    public String getCurrentBranch() {
        return currentBranch;
    }

    public void setCurrentBranch(String currentBranch) {
        this.currentBranch = currentBranch;
    }

    public BranchType getCurrentBranchType() {
        return currentBranchType;
    }

    public void setCurrentBranchType(BranchType currentBranchType) {
        this.currentBranchType = currentBranchType;
    }

    public String getProductionBranch() {
        return productionBranch;
    }

    public void setProductionBranch(String productionBranch) {
        this.productionBranch = productionBranch;
    }

    public String getDevelopmentBranch() {
        return developmentBranch;
    }

    public void setDevelopmentBranch(String developmentBranch) {
        this.developmentBranch = developmentBranch;
    }

    public Map<BranchType, List<String>> getBranchesByType() {
        return branchesByType;
    }

    public void addBranch(BranchType type, String branchName) {
        branchesByType.computeIfAbsent(type, k -> new ArrayList<>()).add(branchName);
    }

    public List<WorkflowViolation> getCurrentViolations() {
        return currentViolations;
    }

    public void addViolation(WorkflowViolation violation) {
        currentViolations.add(violation);
    }

    public void addViolations(List<WorkflowViolation> violations) {
        currentViolations.addAll(violations);
    }

    public List<String> getNextSuggestedActions() {
        return nextSuggestedActions;
    }

    public void addSuggestedAction(String action) {
        nextSuggestedActions.add(action);
    }

    public WorkflowType getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(WorkflowType workflowType) {
        this.workflowType = workflowType;
    }

    public int getActiveFeatureBranches() {
        return activeFeatureBranches;
    }

    public void setActiveFeatureBranches(int activeFeatureBranches) {
        this.activeFeatureBranches = activeFeatureBranches;
    }

    public int getActiveReleaseBranches() {
        return activeReleaseBranches;
    }

    public void setActiveReleaseBranches(int activeReleaseBranches) {
        this.activeReleaseBranches = activeReleaseBranches;
    }

    public int getActiveHotfixBranches() {
        return activeHotfixBranches;
    }

    public void setActiveHotfixBranches(int activeHotfixBranches) {
        this.activeHotfixBranches = activeHotfixBranches;
    }

    public boolean hasUncommittedChanges() {
        return hasUncommittedChanges;
    }

    public void setHasUncommittedChanges(boolean hasUncommittedChanges) {
        this.hasUncommittedChanges = hasUncommittedChanges;
    }

    public int getAheadBy() {
        return aheadBy;
    }

    public void setAheadBy(int aheadBy) {
        this.aheadBy = aheadBy;
    }

    public int getBehindBy() {
        return behindBy;
    }

    public void setBehindBy(int behindBy) {
        this.behindBy = behindBy;
    }

    public boolean hasErrors() {
        return currentViolations.stream()
                .anyMatch(v -> v.getSeverity() == ViolationSeverity.ERROR);
    }

    public boolean hasWarnings() {
        return currentViolations.stream()
                .anyMatch(v -> v.getSeverity() == ViolationSeverity.WARNING);
    }

    public ViolationSeverity getOverallStatus() {
        if (hasErrors()) {
            return ViolationSeverity.ERROR;
        }
        if (hasWarnings()) {
            return ViolationSeverity.WARNING;
        }
        return ViolationSeverity.INFO;
    }
}
