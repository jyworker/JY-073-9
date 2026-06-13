package com.az.gitember.handler;

import com.az.gitember.data.MergeDialogResult;
import com.az.gitember.data.workflow.ViolationSeverity;
import com.az.gitember.data.workflow.WorkflowViolation;
import com.az.gitember.service.Context;
import com.az.gitember.service.WorkflowEngineService;
import com.az.gitember.ui.MergeDialog;
import com.az.gitember.ui.StatusBar;
import org.eclipse.jgit.api.MergeResult;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MergeBranchHandler extends AbstractAsyncHandler<MergeResult> {

    private final String branchFullName;
    private final MergeDialogResult dialogResult;

    public MergeBranchHandler(Component parent, StatusBar statusBar,
                              String branchFullName, MergeDialogResult dialogResult) {
        super(parent, statusBar);
        this.branchFullName = branchFullName;
        this.dialogResult   = dialogResult;
    }

    @Override
    protected String getOperationName() {
        return "Merge";
    }

    @Override
    protected MergeResult doInBackground() throws Exception {
        MergeResult result = Context.getGitRepoService().mergeBranch(
                branchFullName,
                dialogResult.getCommitMessage(),
                dialogResult.isSquash(),
                dialogResult.getFastForwardMode());
        Context.updateAll();
        return result;
    }

    @Override
    protected void onSuccess(MergeResult result) {
        String status = result.getMergeStatus().toString();
        statusBar.setStatus("Merge: " + status);
        JOptionPane.showMessageDialog(parent,
                "Merge result: " + status,
                "Merge", JOptionPane.INFORMATION_MESSAGE);
        Context.fireWorkflowStateChanged();
    }

    public static void showAndExecute(Frame parent, StatusBar statusBar,
                                      String branchFullName, String branchShortName) {
        String workingBranchName = Context.getWorkingBranch() != null
                ? Context.getWorkingBranch().getShortName() : "current";

        WorkflowEngineService engine = Context.getWorkflowEngine();
        if (engine.hasWorkflow()) {
            List<WorkflowViolation> violations = engine.validateMerge(branchShortName, workingBranchName);
            if (!violations.isEmpty()) {
                boolean hasErrors = violations.stream()
                        .anyMatch(v -> v.getSeverity() == ViolationSeverity.ERROR);
                if (hasErrors) {
                    StringBuilder sb = new StringBuilder("Workflow violations prevent this merge:\n\n");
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
                    StringBuilder sb = new StringBuilder("Workflow warnings for merging '")
                            .append(branchShortName).append("' into '").append(workingBranchName).append("':\n\n");
                    violations.stream().filter(v -> v.getSeverity() == ViolationSeverity.WARNING)
                            .forEach(v -> sb.append("  ⚠ ").append(v.getMessage()).append("\n"));
                    sb.append("\nProceed anyway?");
                    int choice = JOptionPane.showConfirmDialog(parent, sb.toString(),
                            "Workflow Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (choice != JOptionPane.YES_OPTION) return;
                }
            }
        }

        MergeDialog dialog = new MergeDialog(parent, branchShortName, workingBranchName);
        dialog.setVisible(true);

        MergeDialogResult result = dialog.getResult();
        if (result != null) {
            new MergeBranchHandler(parent, statusBar, branchFullName, result).execute();
        }
    }
}
