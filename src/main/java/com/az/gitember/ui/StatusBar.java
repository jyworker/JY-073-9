package com.az.gitember.ui;

import com.az.gitember.data.workflow.ViolationSeverity;
import com.az.gitember.data.workflow.WorkflowState;
import com.az.gitember.data.workflow.WorkflowViolation;
import com.az.gitember.service.Context;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StatusBar extends JPanel {

    private final JLabel statusLabel;
    private final JProgressBar progressBar;
    private final JLabel workflowIndicator;

    public StatusBar() {
        setLayout(new BorderLayout(5, 0));
        setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));

        statusLabel = new JLabel("Ready");
        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(300, 4));
        progressBar.setVisible(false);

        workflowIndicator = new JLabel();
        workflowIndicator.setOpaque(true);
        workflowIndicator.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(1, 6, 1, 6)
        ));
        workflowIndicator.setFont(workflowIndicator.getFont().deriveFont(Font.BOLD, 11f));
        workflowIndicator.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        workflowIndicator.setVisible(false);
        workflowIndicator.setToolTipText("Click to view workflow status");
        workflowIndicator.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                MainFrame frame = (MainFrame) Context.getMainFrame();
                if (frame != null) {
                    frame.getTreePanel().getTree().setSelectionRow(
                            findWorkflowRow(frame));
                }
            }
        });

        int barHeight = progressBar.getPreferredSize().height;
        JPanel progressWrapper = new JPanel(new BorderLayout()) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width, barHeight);
            }
            @Override public Dimension getMinimumSize() {
                return new Dimension(0, barHeight);
            }
            @Override public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, barHeight);
            }
        };
        progressWrapper.setOpaque(false);
        progressWrapper.add(progressBar, BorderLayout.CENTER);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(statusLabel, BorderLayout.WEST);
        leftPanel.add(workflowIndicator, BorderLayout.EAST);

        add(leftPanel, BorderLayout.WEST);
        add(progressWrapper, BorderLayout.SOUTH);

        Context.addPropertyChangeListener(Context.PROP_WORKFLOW_STATE, e -> {
            updateWorkflowIndicator();
        });
    }

    private int findWorkflowRow(MainFrame frame) {
        javax.swing.JTree tree = frame.getTreePanel().getTree();
        for (int i = 0; i < tree.getRowCount(); i++) {
            javax.swing.tree.TreePath path = tree.getPathForRow(i);
            if (path != null) {
                Object comp = path.getLastPathComponent();
                if (comp instanceof javax.swing.tree.DefaultMutableTreeNode node
                        && node.getUserObject() instanceof MainTreeCellRenderer.TreeNodeData data
                        && data.type() == MainTreeCellRenderer.NodeType.WORKFLOW) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void updateWorkflowIndicator() {
        SwingUtilities.invokeLater(() -> {
            if (Context.getWorkflowEngine() == null || !Context.getWorkflowEngine().hasWorkflow()) {
                workflowIndicator.setVisible(false);
                return;
            }

            WorkflowState state = Context.getWorkflowEngine().getCurrentState();
            List<WorkflowViolation> violations = state.getCurrentViolations();

            String text;
            Color bg;
            Color fg;

            if (state.hasErrors()) {
                long errorCount = violations.stream()
                        .filter(v -> v.getSeverity() == ViolationSeverity.ERROR).count();
                text = "⚠ " + errorCount + " Error" + (errorCount > 1 ? "s" : "");
                bg = new Color(234, 67, 53);
                fg = Color.WHITE;
            } else if (state.hasWarnings()) {
                long warnCount = violations.stream()
                        .filter(v -> v.getSeverity() == ViolationSeverity.WARNING).count();
                text = "⚡ " + warnCount + " Warning" + (warnCount > 1 ? "s" : "");
                bg = new Color(251, 140, 0);
                fg = Color.WHITE;
            } else {
                text = "✓ " + Context.getWorkflowEngine().getWorkflowType().getDisplayName();
                bg = new Color(52, 168, 83);
                fg = Color.WHITE;
            }

            workflowIndicator.setText(text);
            workflowIndicator.setBackground(bg);
            workflowIndicator.setForeground(fg);
            workflowIndicator.setVisible(true);
        });
    }

    public void setStatus(String text) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(text));
    }

    public void showProgress(boolean visible) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setVisible(visible);
            progressBar.setIndeterminate(visible);
        });
    }

    public void setProgress(int value, int max) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setVisible(true);
            progressBar.setIndeterminate(false);
            progressBar.setMaximum(max);
            progressBar.setValue(value);
        });
    }

    public void clearProgress() {
        SwingUtilities.invokeLater(() -> {
            progressBar.setVisible(false);
            progressBar.setValue(0);
            statusLabel.setText("Ready");
        });
    }
}
