package com.az.gitember.dialog;

import com.az.gitember.data.workflow.BranchType;
import com.az.gitember.data.workflow.ViolationSeverity;
import com.az.gitember.data.workflow.WorkflowViolation;
import com.az.gitember.service.Context;
import com.az.gitember.service.WorkflowEngineService;
import com.az.gitember.ui.misc.Util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class WorkflowBranchDialog extends JDialog {

    private final WorkflowEngineService workflowEngine;
    private final String currentBranchName;

    private JComboBox<BranchType> branchTypeCombo;
    private JTextField descriptionField;
    private JTextField branchNameField;
    private JLabel parentBranchLabel;
    private JLabel exampleLabel;
    private JPanel violationsPanel;
    private JButton okButton;
    private JButton cancelButton;

    private boolean confirmed = false;

    public WorkflowBranchDialog(Frame parent, String currentBranchName) {
        super(parent, "Create Workflow Branch", true);
        this.workflowEngine = Context.getWorkflowEngine();
        this.currentBranchName = currentBranchName;
        initializeUI();
        updateBranchTypeDetails();
    }

    private void initializeUI() {
        setSize(550, 480);
        setLocationRelativeTo(getOwner());
        setResizable(true);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createViolationsPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        Util.bindEscapeToDispose(this);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Branch Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Branch Type:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        DefaultComboBoxModel<BranchType> model = new DefaultComboBoxModel<>();
        List<BranchType> availableTypes = workflowEngine.getAvailableBranchTypes();
        for (BranchType type : availableTypes) {
            if (!type.isLongLived() && type != BranchType.UNKNOWN) {
                model.addElement(type);
            }
        }
        branchTypeCombo = new JComboBox<>(model);
        branchTypeCombo.setRenderer(new BranchTypeRenderer());
        branchTypeCombo.addActionListener(e -> updateBranchTypeDetails());
        panel.add(branchTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Description:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        descriptionField = new JTextField(30);
        descriptionField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateGeneratedBranchName(); }
            @Override public void removeUpdate(DocumentEvent e) { updateGeneratedBranchName(); }
            @Override public void changedUpdate(DocumentEvent e) { updateGeneratedBranchName(); }
        });
        panel.add(descriptionField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(new JLabel("Branch Name:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        branchNameField = new JTextField(30);
        branchNameField.setEditable(false);
        branchNameField.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        branchNameField.setBackground(new Color(245, 245, 245));
        panel.add(branchNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panel.add(new JLabel("Parent Branch:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        parentBranchLabel = new JLabel();
        parentBranchLabel.setFont(parentBranchLabel.getFont().deriveFont(Font.BOLD));
        panel.add(parentBranchLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        JLabel exLabel = new JLabel("Example:");
        panel.add(exLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        exampleLabel = new JLabel();
        exampleLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        exampleLabel.setForeground(new Color(100, 100, 100));
        panel.add(exampleLabel, gbc);

        return panel;
    }

    private JPanel createViolationsPanel() {
        violationsPanel = new JPanel(new BorderLayout());
        violationsPanel.setBorder(BorderFactory.createTitledBorder("Validation"));
        violationsPanel.setVisible(false);
        return violationsPanel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        okButton = new JButton("Create Branch");
        okButton.setFont(okButton.getFont().deriveFont(Font.BOLD));
        okButton.addActionListener(e -> {
            String branchName = branchNameField.getText().trim();
            if (branchName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Branch name cannot be empty",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<WorkflowViolation> violations = workflowEngine.validateBranchCreate(
                    branchName, resolveParentBranchName());
            boolean hasErrors = violations.stream()
                    .anyMatch(v -> v.getSeverity() == ViolationSeverity.ERROR);
            if (hasErrors) {
                StringBuilder sb = new StringBuilder("Workflow violations prevent creating this branch:\n\n");
                violations.forEach(v -> sb.append("  [").append(v.getSeverity().getDisplayName())
                        .append("] ").append(v.getMessage()).append("\n"));
                JOptionPane.showMessageDialog(this, sb.toString(),
                        "Workflow Violation", JOptionPane.ERROR_MESSAGE);
                return;
            }
            confirmed = true;
            dispose();
        });

        panel.add(cancelButton);
        panel.add(okButton);

        return panel;
    }

    private void updateBranchTypeDetails() {
        BranchType selected = (BranchType) branchTypeCombo.getSelectedItem();
        if (selected == null) return;

        String example = workflowEngine.getBranchNamingExample(selected);
        exampleLabel.setText(example);

        String parentBranch = getDefaultParentBranch(selected);
        parentBranchLabel.setText(parentBranch);
        parentBranchLabel.setForeground(new Color(66, 133, 244));

        updateGeneratedBranchName();
    }

    private String getDefaultParentBranch(BranchType type) {
        return switch (type) {
            case FEATURE -> workflowEngine.getCurrentWorkflow().getDefaultBaseBranchForFeature();
            case RELEASE -> workflowEngine.getCurrentWorkflow().getDefaultBaseBranchForRelease();
            case HOTFIX -> workflowEngine.getCurrentWorkflow().getDefaultBaseBranchForHotfix();
            case BUGFIX -> workflowEngine.getCurrentWorkflow().getDefaultBaseBranchForFeature();
            case SUPPORT -> workflowEngine.getCurrentWorkflow().getDefaultBaseBranchForHotfix();
            default -> currentBranchName;
        };
    }

    private void updateGeneratedBranchName() {
        BranchType selected = (BranchType) branchTypeCombo.getSelectedItem();
        if (selected == null) return;

        String description = descriptionField.getText().trim();
        String branchName = workflowEngine.suggestBranchName(selected, description);
        branchNameField.setText(branchName);

        updateViolations(branchName);
    }

    private void updateViolations(String branchName) {
        List<WorkflowViolation> violations = workflowEngine.validateBranchCreate(
                branchName, resolveParentBranchName());

        violationsPanel.removeAll();

        if (violations.isEmpty()) {
            violationsPanel.setVisible(false);
            return;
        }

        violationsPanel.setVisible(true);

        boolean hasErrors = violations.stream()
                .anyMatch(v -> v.getSeverity() == ViolationSeverity.ERROR);
        boolean hasWarnings = violations.stream()
                .anyMatch(v -> v.getSeverity() == ViolationSeverity.WARNING);

        String title;
        Color color;
        if (hasErrors) {
            title = "Errors (" + violations.stream()
                    .filter(v -> v.getSeverity() == ViolationSeverity.ERROR).count() + "):";
            color = new Color(234, 67, 53);
        } else if (hasWarnings) {
            title = "Warnings (" + violations.stream()
                    .filter(v -> v.getSeverity() == ViolationSeverity.WARNING).count() + "):";
            color = new Color(251, 140, 0);
        } else {
            title = "Info:";
            color = new Color(66, 133, 244);
        }

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        titleLabel.setForeground(color);

        StringBuilder html = new StringBuilder("<html>");
        for (WorkflowViolation v : violations) {
            html.append("<b style='color:")
                .append(colorToHex(v.getSeverity())).append("'>[")
                .append(v.getSeverity().getDisplayName()).append("]</b> ")
                .append(escapeHtml(v.getMessage()));
            if (v.hasSuggestion()) {
                html.append(" <i style='color:#4285f4'>→ ").append(escapeHtml(v.getSuggestion())).append("</i>");
            }
            html.append("<br>");
        }
        html.append("</html>");

        JLabel detailsLabel = new JLabel(html.toString());
        detailsLabel.setFont(detailsLabel.getFont().deriveFont(Font.PLAIN, 11f));

        violationsPanel.add(titleLabel, BorderLayout.NORTH);
        violationsPanel.add(detailsLabel, BorderLayout.CENTER);
        violationsPanel.revalidate();
        violationsPanel.repaint();
    }

    private String resolveParentBranchName() {
        BranchType selected = (BranchType) branchTypeCombo.getSelectedItem();
        if (selected == null) return currentBranchName;
        return getDefaultParentBranch(selected);
    }

    private String colorToHex(ViolationSeverity severity) {
        return switch (severity) {
            case ERROR   -> "#EA4335";
            case WARNING -> "#FB8C00";
            case INFO    -> "#4285F4";
        };
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getBranchName() {
        return branchNameField.getText().trim();
    }

    public String getParentBranchName() {
        return resolveParentBranchName();
    }

    private static class BranchTypeRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof BranchType type) {
                setText(type.getName().toUpperCase() + " - " + type.getDescription());
            }
            return this;
        }
    }
}
