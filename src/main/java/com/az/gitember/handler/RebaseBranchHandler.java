package com.az.gitember.handler;

import com.az.gitember.data.workflow.ViolationSeverity;
import com.az.gitember.data.workflow.WorkflowViolation;
import com.az.gitember.service.Context;
import com.az.gitember.service.WorkflowEngineService;
import com.az.gitember.ui.StatusBar;
import org.eclipse.jgit.api.RebaseResult;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RebaseBranchHandler extends AbstractAsyncHandler<RebaseResult> {

    private final String branchFullName;

    public RebaseBranchHandler(Component parent, StatusBar statusBar, String branchFullName) {
        super(parent, statusBar);
        this.branchFullName = branchFullName;
    }

    @Override
    protected String getOperationName() {
        return "Rebase";
    }

    @Override
    protected RebaseResult doInBackground() throws Exception {
        RebaseResult result = Context.getGitRepoService().rebaseBranch(branchFullName);
        Context.updateAll();
        Context.fireWorkflowStateChanged();
        return result;
    }

    @Override
    protected void onSuccess(RebaseResult result) {
        String status = result.getStatus().toString();
        statusBar.setStatus("Rebase: " + status);
        JOptionPane.showMessageDialog(parent,
                "Rebase result: " + status,
                "Rebase", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows confirmation and executes.
     */
    public static void showAndExecute(Component parent, StatusBar statusBar,
                                      String branchFullName, String branchShortName) {
        String workingBranchName = Context.getWorkingBranch() != null
                ? Context.getWorkingBranch().getShortName() : "current";

        WorkflowEngineService engine = Context.getWorkflowEngine();
        if (engine.hasWorkflow()) {
            List<WorkflowViolation> violations = engine.validateRebase(branchShortName, workingBranchName);
            if (!violations.isEmpty()) {
                boolean hasErrors = violations.stream()
                        .anyMatch(v -> v.getSeverity() == ViolationSeverity.ERROR);
                if (hasErrors) {
                    StringBuilder sb = new StringBuilder("Workflow violations prevent this rebase:\n\n");
                    violations.forEach(v -> sb.append("  [").append(v.getSeverity().getDisplayName())
                            .append("] ").append(v.getMessage()).append("\n"));
                    violations.stream().filter(WorkflowViolation::hasSuggestion)
                            .forEach(v -> sb.append("  → ").append(v.getSuggestion()).append("\n"));
                    JOptionPane.showMessageDialog(parent, sb.toString(),
                            "Workflow Violation", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                long warnCount = violations.stream()
                        .filter(v -> v.getSeverity() == ViolationSeverity.WARNING).count();
                if (warnCount > 0) {
                    StringBuilder sb = new StringBuilder("Workflow warnings for rebasing '")
                            .append(branchShortName).append("' onto '").append(workingBranchName).append("':\n\n");
                    violations.stream().filter(v -> v.getSeverity() == ViolationSeverity.WARNING)
                            .forEach(v -> sb.append("  ⚠ ").append(v.getMessage()).append("\n"));
                    sb.append("\nProceed anyway?");
                    int choice = JOptionPane.showConfirmDialog(parent, sb.toString(),
                            "Workflow Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (choice != JOptionPane.YES_OPTION) return;
                }
            }
        }

        int result = JOptionPane.showConfirmDialog(parent,
                "Rebase " + branchShortName + " onto " + workingBranchName + "?",
                "Rebase Branch", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            new RebaseBranchHandler(parent, statusBar, branchFullName).execute();
        }
    }
}
