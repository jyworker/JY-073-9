package com.az.gitember.data.workflow;

import java.util.List;

public final class WorkflowGuide {

    private WorkflowGuide() {
    }

    public static void generateSuggestions(WorkflowState state, WorkflowTemplate workflow) {
        if (state == null || workflow == null) {
            return;
        }

        WorkflowType type = workflow.getWorkflowType();

        switch (type) {
            case GIT_FLOW -> generateGitFlowSuggestions(state, workflow);
            case GITHUB_FLOW -> generateGitHubFlowSuggestions(state, workflow);
            case TRUNK_BASED -> generateTrunkBasedSuggestions(state, workflow);
            default -> {
            }
        }

        if (state.hasUncommittedChanges()) {
            state.addSuggestedAction("Commit or stash your uncommitted changes");
        }

        if (state.getBehindBy() > 0) {
            state.addSuggestedAction("Pull latest changes from remote to stay up to date");
        }

        if (state.getAheadBy() > 0) {
            state.addSuggestedAction("Push your " + state.getAheadBy() + " local commits to remote");
        }
    }

    private static void generateGitFlowSuggestions(WorkflowState state, WorkflowTemplate workflow) {
        BranchType currentType = state.getCurrentBranchType();

        if (currentType == BranchType.FEATURE) {
            state.addSuggestedAction("Complete your feature work on '" + state.getCurrentBranch() + "'");
            state.addSuggestedAction("When ready, create a Pull Request to merge into 'develop'");
            state.addSuggestedAction("After PR approval, merge and delete the feature branch");
        } else if (currentType == BranchType.RELEASE) {
            state.addSuggestedAction("Finalize release preparation on '" + state.getCurrentBranch() + "'");
            state.addSuggestedAction("Bump version numbers and update changelog");
            state.addSuggestedAction("Merge release into both 'main' and 'develop'");
            state.addSuggestedAction("Tag the release on 'main' with the version number");
        } else if (currentType == BranchType.HOTFIX) {
            state.addSuggestedAction("Apply the hotfix on '" + state.getCurrentBranch() + "'");
            state.addSuggestedAction("Test the fix thoroughly");
            state.addSuggestedAction("Merge hotfix into both 'main' and 'develop'");
            state.addSuggestedAction("Tag the hotfix on 'main'");
        } else if (currentType == BranchType.DEVELOP) {
            state.addSuggestedAction("Create a feature branch for new development");
            if (state.getActiveReleaseBranches() > 0) {
                state.addSuggestedAction("Note: There is an active release branch - avoid destabilizing develop");
            }
        } else if (currentType == BranchType.MAIN || currentType == BranchType.MASTER) {
            state.addSuggestedAction("Direct commits to '" + state.getCurrentBranch() + "' are not allowed in GitFlow");
            state.addSuggestedAction("Create a hotfix branch for production issues");
            state.addSuggestedAction("Create a release branch for new versions");
        } else {
            state.addSuggestedAction("Switch to 'develop' to start new feature work");
            state.addSuggestedAction("Or create a feature branch from 'develop'");
        }
    }

    private static void generateGitHubFlowSuggestions(WorkflowState state, WorkflowTemplate workflow) {
        BranchType currentType = state.getCurrentBranchType();

        if (currentType == BranchType.FEATURE || currentType == BranchType.HOTFIX || currentType == BranchType.BUGFIX) {
            state.addSuggestedAction("Complete your work on '" + state.getCurrentBranch() + "'");
            state.addSuggestedAction("Push branch and open a Pull Request to 'main'");
            state.addSuggestedAction("Request code review and ensure CI checks pass");
            state.addSuggestedAction("After approval, merge to 'main' and delete the branch");
            state.addSuggestedAction("Deploy 'main' to production");
        } else if (currentType == BranchType.MAIN || currentType == BranchType.MASTER) {
            state.addSuggestedAction("Create a feature branch from 'main' for your changes");
            state.addSuggestedAction("All changes to 'main' require a Pull Request");
        } else {
            state.addSuggestedAction("Create a feature branch from 'main' to start working");
        }
    }

    private static void generateTrunkBasedSuggestions(WorkflowState state, WorkflowTemplate workflow) {
        BranchType currentType = state.getCurrentBranchType();

        if (currentType == BranchType.FEATURE) {
            state.addSuggestedAction("Keep this feature branch short-lived (hours/days)");
            state.addSuggestedAction("Merge small, atomic changes to 'main' frequently");
            state.addSuggestedAction("Use feature flags for incomplete functionality");
            state.addSuggestedAction("Rebase on 'main' regularly to avoid merge conflicts");
        } else if (currentType == BranchType.MAIN || currentType == BranchType.MASTER) {
            state.addSuggestedAction("Direct commits to trunk are allowed for small changes");
            state.addSuggestedAction("For larger changes, create a short-lived feature branch");
            state.addSuggestedAction("Ensure all CI checks pass before pushing to trunk");
        } else {
            state.addSuggestedAction("Commit directly to 'main' for small, safe changes");
            state.addSuggestedAction("Or create a short-lived feature branch for larger work");
        }
    }

    public static String getWorkflowStepDescription(WorkflowType type, int step) {
        return switch (type) {
            case GIT_FLOW -> getGitFlowStep(step);
            case GITHUB_FLOW -> getGitHubFlowStep(step);
            case TRUNK_BASED -> getTrunkBasedStep(step);
            default -> "No workflow selected";
        };
    }

    private static String getGitFlowStep(int step) {
        return switch (step) {
            case 1 -> "1. Create 'develop' branch from 'main'";
            case 2 -> "2. Create 'feature/*' branches from 'develop'";
            case 3 -> "3. Complete feature work and merge to 'develop'";
            case 4 -> "4. Create 'release/*' from 'develop' for release prep";
            case 5 -> "5. Merge release to 'main' and 'develop', tag version";
            case 6 -> "6. For hotfixes: create 'hotfix/*' from 'main'";
            case 7 -> "7. Merge hotfix to 'main' and 'develop', tag version";
            default -> "Invalid step";
        };
    }

    private static String getGitHubFlowStep(int step) {
        return switch (step) {
            case 1 -> "1. Anything in 'main' is deployable";
            case 2 -> "2. Create a feature branch from 'main'";
            case 3 -> "3. Commit changes and push to the feature branch";
            case 4 -> "4. Open a Pull Request to 'main'";
            case 5 -> "5. Code review and discussion";
            case 6 -> "6. Reviewer approves and CI passes";
            case 7 -> "7. Merge to 'main' and deploy immediately";
            default -> "Invalid step";
        };
    }

    private static String getTrunkBasedStep(int step) {
        return switch (step) {
            case 1 -> "1. Developers work directly on 'main' (trunk)";
            case 2 -> "2. Small, atomic commits pushed frequently";
            case 3 -> "3. CI runs on every commit - must stay green";
            case 4 -> "4. Short-lived feature branches for larger changes";
            case 5 -> "5. Feature flags hide incomplete work";
            case 6 -> "6. PR review for feature branches before merge";
            case 7 -> "7. Release from trunk at any time";
            default -> "Invalid step";
        };
    }

    public static List<String> getWorkflowSteps(WorkflowType type) {
        return switch (type) {
            case GIT_FLOW -> List.of(
                    "Create 'develop' from 'main'",
                    "Create feature branches from 'develop'",
                    "Develop features and merge to 'develop'",
                    "Create release branch from 'develop'",
                    "Release: merge to 'main' and 'develop', tag",
                    "Hotfix: create from 'main', merge to both, tag"
            );
            case GITHUB_FLOW -> List.of(
                    "'main' is always deployable",
                    "Create feature branch from 'main'",
                    "Commit and push regularly",
                    "Open Pull Request to 'main'",
                    "Code review and CI checks",
                    "Merge and deploy 'main'"
            );
            case TRUNK_BASED -> List.of(
                    "Commit small changes directly to 'main'",
                    "CI must stay green at all times",
                    "Use short-lived feature branches",
                    "Hide incomplete work with feature flags",
                    "Review code before merging to trunk",
                    "Release from trunk on demand"
            );
            default -> List.of("No workflow selected");
        };
    }
}
