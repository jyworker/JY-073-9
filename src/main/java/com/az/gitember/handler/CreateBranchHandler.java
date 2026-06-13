package com.az.gitember.handler;

import com.az.gitember.data.workflow.ViolationSeverity;
import com.az.gitember.data.workflow.WorkflowViolation;
import com.az.gitember.dialog.WorkflowBranchDialog;
import com.az.gitember.service.Context;
import com.az.gitember.service.GitemberUtil;
import com.az.gitember.service.WorkflowEngineService;
import com.az.gitember.ui.StatusBar;

import javax.swing.*;
import java.awt.*;

public class CreateBranchHandler extends AbstractAsyncHandler<String> {

    private final String baseBranchFullName;
    private final String newBranchName;

    public CreateBranchHandler(Component parent, StatusBar statusBar,
                               String baseBranchFullName, String newBranchName) {
        super(parent, statusBar);
        this.baseBranchFullName = baseBranchFullName;
        this.newBranchName = newBranchName;
    }

    @Override
    protected String getOperationName() {
        return "Create branch " + newBranchName;
    }

    @Override
    protected String doInBackground() throws Exception {
        Context.getGitRepoService().createBranch(baseBranchFullName, newBranchName);
        Context.getGitRepoService().checkoutBranch(newBranchName, null);
        Context.updateBranches();
        Context.updateWorkingBranch();
        return newBranchName;
    }

    @Override
    protected void onSuccess(String result) {
        statusBar.setStatus("Created and checked out branch " + result);
        Context.fireWorkflowStateChanged();
    }

    public static void showAndExecute(Component parent, StatusBar statusBar, String baseBranchFullName, boolean isRemote) {
        WorkflowEngineService engine = Context.getWorkflowEngine();

        if (engine.hasWorkflow()) {
            String currentBranch = GitemberUtil.getLastPart(baseBranchFullName);
            WorkflowBranchDialog dialog = new WorkflowBranchDialog(
                    (Frame) SwingUtilities.getWindowAncestor(parent), currentBranch);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                String branchName = dialog.getBranchName();
                String parentBranch = dialog.getParentBranchName();
                new CreateBranchHandler(parent, statusBar, "refs/heads/" + parentBranch, branchName).execute();
            }
            return;
        }

        String newBranchName = "New branch name:";
        String branchTitle = "Create Branch";
        if (isRemote) {
             newBranchName = "New local branch name:";
             branchTitle = "Create local branch";
        }
        String namePreset = "";
        if (isRemote) {
            namePreset = GitemberUtil.getLastPart(baseBranchFullName);
        }

        String name = (String) JOptionPane.showInputDialog(
                parent,
                newBranchName,
                branchTitle,
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                namePreset
        );

        if (name != null && !name.isBlank()) {
            new CreateBranchHandler(parent, statusBar, baseBranchFullName, name.trim()).execute();
        }
    }
}
