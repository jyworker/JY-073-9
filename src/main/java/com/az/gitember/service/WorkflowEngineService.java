package com.az.gitember.service;

import com.az.gitember.data.ScmBranch;
import com.az.gitember.data.workflow.*;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WorkflowEngineService {

    private static final Logger log = Logger.getLogger(WorkflowEngineService.class.getName());

    private final GitRepoService gitRepoService;
    private WorkflowTemplate currentWorkflow;
    private final CommitMessageValidator commitMessageValidator;

    public WorkflowEngineService(GitRepoService gitRepoService) {
        this.gitRepoService = gitRepoService;
        this.currentWorkflow = WorkflowTemplateFactory.createDefault();
        this.commitMessageValidator = new CommitMessageValidator();
    }

    public void setWorkflowType(WorkflowType workflowType) {
        this.currentWorkflow = WorkflowTemplateFactory.createTemplate(workflowType);
        log.log(Level.INFO, "Workflow changed to: {0}", workflowType.getDisplayName());
    }

    public WorkflowTemplate getCurrentWorkflow() {
        return currentWorkflow;
    }

    public WorkflowType getWorkflowType() {
        return currentWorkflow.getWorkflowType();
    }

    public CommitMessageValidator getCommitMessageValidator() {
        return commitMessageValidator;
    }

    public WorkflowState getCurrentState() {
        WorkflowState state = new WorkflowState();
        state.setWorkflowType(currentWorkflow.getWorkflowType());

        try {
            List<ScmBranch> branches = gitRepoService.getBranches();
            ScmBranch currentBranch = null;

            for (ScmBranch branch : branches) {
                if (branch.isHead()) {
                    currentBranch = branch;
                }

                BranchType branchType = currentWorkflow.classifyBranch(branch.getShortName());
                state.addBranch(branchType, branch.getShortName());

                switch (branchType) {
                    case FEATURE -> state.setActiveFeatureBranches(state.getActiveFeatureBranches() + 1);
                    case RELEASE -> state.setActiveReleaseBranches(state.getActiveReleaseBranches() + 1);
                    case HOTFIX -> state.setActiveHotfixBranches(state.getActiveHotfixBranches() + 1);
                    default -> {
                    }
                }
            }

            if (currentBranch != null) {
                state.setCurrentBranch(currentBranch.getShortName());
                state.setCurrentBranchType(currentWorkflow.classifyBranch(currentBranch.getShortName()));
                state.setAheadBy(currentBranch.getAheadCount());
                state.setBehindBy(currentBranch.getBehindCount());
            }

            state.setProductionBranch(currentWorkflow.getProductionBranch());
            state.setDevelopmentBranch(currentWorkflow.getDevelopmentBranch());

            boolean hasUncommitted = Context.getStatusList() != null && !Context.getStatusList().isEmpty();
            state.setHasUncommittedChanges(hasUncommitted);

            WorkflowGuide.generateSuggestions(state, currentWorkflow);

        } catch (Exception e) {
            log.log(Level.WARNING, "Failed to build workflow state", e);
            state.addViolation(new WorkflowViolation(
                    ViolationSeverity.WARNING,
                    "state-collection-error",
                    "Unable to collect complete workflow state",
                    "Some workflow information may be unavailable"
            ));
        }

        return state;
    }

    public List<WorkflowViolation> validateBranchCreate(String branchName, String parentBranchName) {
        List<WorkflowViolation> violations = new ArrayList<>();
        violations.addAll(currentWorkflow.validateBranchCreate(branchName, parentBranchName));
        return violations;
    }

    public List<WorkflowViolation> validateCommit(String branchName, String commitMessage) {
        List<WorkflowViolation> violations = new ArrayList<>();
        violations.addAll(currentWorkflow.validateCommit(branchName, commitMessage));
        violations.addAll(commitMessageValidator.validate(commitMessage));
        return violations;
    }

    public List<WorkflowViolation> validateMerge(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = new ArrayList<>();
        violations.addAll(currentWorkflow.validateMerge(sourceBranch, targetBranch));
        return violations;
    }

    public List<WorkflowViolation> validatePullRequest(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = new ArrayList<>();
        violations.addAll(currentWorkflow.validatePullRequest(sourceBranch, targetBranch));
        return violations;
    }

    public List<WorkflowViolation> validateRebase(String sourceBranch, String targetBranch) {
        List<WorkflowViolation> violations = new ArrayList<>();
        violations.addAll(currentWorkflow.validateRebase(sourceBranch, targetBranch));
        return violations;
    }

    public String suggestBranchName(BranchType branchType, String description) {
        String baseName = description != null ? description.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "") : "unnamed";

        return switch (branchType) {
            case FEATURE -> "feature/" + baseName;
            case RELEASE -> "release/" + baseName;
            case HOTFIX -> "hotfix/" + baseName;
            case BUGFIX -> "bugfix/" + baseName;
            case SUPPORT -> "support/" + baseName;
            default -> baseName;
        };
    }

    public BranchType getBranchType(String branchName) {
        return currentWorkflow.classifyBranch(branchName);
    }

    public boolean hasWorkflow() {
        return currentWorkflow.getWorkflowType() != WorkflowType.NONE;
    }

    public List<WorkflowViolation> validateAll(String currentBranch, String commitMessage) {
        List<WorkflowViolation> allViolations = new ArrayList<>();
        allViolations.addAll(validateCommit(currentBranch, commitMessage));
        WorkflowState state = getCurrentState();
        allViolations.addAll(state.getCurrentViolations());
        return allViolations;
    }

    public List<BranchType> getAvailableBranchTypes() {
        return currentWorkflow.getBranchRules().stream()
                .map(BranchRule::getBranchType)
                .distinct()
                .toList();
    }

    public String getBranchNamingExample(BranchType branchType) {
        return currentWorkflow.getBranchRules().stream()
                .filter(rule -> rule.getBranchType() == branchType)
                .map(BranchRule::getNamingExample)
                .findFirst()
                .orElse("feature/example-name");
    }

    public String getBranchDescription(BranchType branchType) {
        return currentWorkflow.getBranchRules().stream()
                .filter(rule -> rule.getBranchType() == branchType)
                .map(BranchRule::getDescription)
                .findFirst()
                .orElse(branchType.getDescription());
    }

    public boolean requiresPullRequest(String branchName) {
        return currentWorkflow.getRuleForBranch(branchName)
                .map(BranchRule::isRequiresPullRequest)
                .orElse(false);
    }

    public boolean allowsDirectCommits(String branchName) {
        return currentWorkflow.getRuleForBranch(branchName)
                .map(BranchRule::isAllowsDirectCommits)
                .orElse(true);
    }

    public List<String> getAllowedParentBranches(String branchName) {
        BranchType branchType = currentWorkflow.classifyBranch(branchName);
        return currentWorkflow.getBranchRules().stream()
                .filter(rule -> rule.getAllowedParentTypes().contains(branchType))
                .map(BranchRule::getNamingExample)
                .toList();
    }

    public List<String> getNextSuggestedActions() {
        return getCurrentState().getNextSuggestedActions();
    }

    public ViolationSeverity getCurrentStatusSeverity() {
        return getCurrentState().getOverallStatus();
    }

    public boolean hasErrors() {
        return getCurrentState().hasErrors();
    }

    public boolean hasWarnings() {
        return getCurrentState().hasWarnings();
    }
}