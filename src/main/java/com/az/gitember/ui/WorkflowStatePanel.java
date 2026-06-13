package com.az.gitember.ui;

import com.az.gitember.data.workflow.*;
import com.az.gitember.service.WorkflowEngineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class WorkflowStatePanel extends JPanel {

    private final WorkflowEngineService workflowEngine;
    private JLabel workflowNameLabel;
    private JLabel currentBranchLabel;
    private JLabel statusIndicatorLabel;
    private JTextArea suggestionsArea;
    private JPanel branchesPanel;
    private JPanel violationsPanel;
    private JPanel workflowStepsPanel;
    private WorkflowGraphPanel workflowGraphPanel;

    public WorkflowStatePanel(WorkflowEngineService workflowEngine) {
        this.workflowEngine = workflowEngine;
        initializeUI();
        refresh();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(createHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Overview", createOverviewPanel());
        tabbedPane.addTab("Graph", createGraphPanel());
        tabbedPane.addTab("Branches", createBranchesPanel());
        tabbedPane.addTab("Workflow", createWorkflowStepsPanel());
        tabbedPane.addTab("Violations", createViolationsPanel());

        add(tabbedPane, BorderLayout.CENTER);
        add(createLegendPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Workflow Status"),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 5, 2, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("Workflow:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        workflowNameLabel = new JLabel("-");
        workflowNameLabel.setFont(workflowNameLabel.getFont().deriveFont(Font.BOLD, 14f));
        infoPanel.add(workflowNameLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        infoPanel.add(new JLabel("Current Branch:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        currentBranchLabel = new JLabel("-");
        infoPanel.add(currentBranchLabel, gbc);

        headerPanel.add(infoPanel, BorderLayout.CENTER);

        statusIndicatorLabel = new JLabel();
        statusIndicatorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusIndicatorLabel.setFont(statusIndicatorLabel.getFont().deriveFont(Font.BOLD, 16f));
        headerPanel.add(statusIndicatorLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createOverviewPanel() {
        JPanel overviewPanel = new JPanel(new BorderLayout(10, 10));
        overviewPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistics"));
        statsPanel.add(createStatCard("Features", "activeFeatureBranches", new Color(66, 133, 244)));
        statsPanel.add(createStatCard("Releases", "activeReleaseBranches", new Color(52, 168, 83)));
        statsPanel.add(createStatCard("Hotfixes", "activeHotfixBranches", new Color(234, 67, 53)));
        statsPanel.add(createStatCard("Ahead", "aheadBy", new Color(251, 140, 0)));
        statsPanel.add(createStatCard("Behind", "behindBy", new Color(123, 31, 162)));
        statsPanel.add(createStatCard("Uncommitted", "hasUncommittedChanges", new Color(244, 180, 0)));

        overviewPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel suggestionsPanel = new JPanel(new BorderLayout());
        suggestionsPanel.setBorder(BorderFactory.createTitledBorder("Suggested Actions"));

        suggestionsArea = new JTextArea();
        suggestionsArea.setEditable(false);
        suggestionsArea.setLineWrap(true);
        suggestionsArea.setWrapStyleWord(true);
        suggestionsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        suggestionsArea.setBorder(new EmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(suggestionsArea);
        scrollPane.setPreferredSize(new Dimension(0, 150));
        suggestionsPanel.add(scrollPane, BorderLayout.CENTER);

        overviewPanel.add(suggestionsPanel, BorderLayout.CENTER);

        return overviewPanel;
    }

    private JPanel createStatCard(String label, String fieldName, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(label, SwingConstants.CENTER);
        nameLabel.setOpaque(true);
        nameLabel.setBackground(color);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
        nameLabel.setBorder(new EmptyBorder(3, 5, 3, 5));

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 18f));
        valueLabel.setForeground(color);
        valueLabel.setName(fieldName);
        valueLabel.setBorder(new EmptyBorder(8, 5, 8, 5));

        card.add(nameLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JScrollPane createBranchesPanel() {
        branchesPanel = new JPanel();
        branchesPanel.setLayout(new BoxLayout(branchesPanel, BoxLayout.Y_AXIS));
        branchesPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return new JScrollPane(branchesPanel);
    }

    private JPanel createGraphPanel() {
        workflowGraphPanel = new WorkflowGraphPanel(workflowEngine);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));
        panel.add(workflowGraphPanel, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane createWorkflowStepsPanel() {
        workflowStepsPanel = new JPanel();
        workflowStepsPanel.setLayout(new BoxLayout(workflowStepsPanel, BoxLayout.Y_AXIS));
        workflowStepsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return new JScrollPane(workflowStepsPanel);
    }

    private JScrollPane createViolationsPanel() {
        violationsPanel = new JPanel();
        violationsPanel.setLayout(new BoxLayout(violationsPanel, BoxLayout.Y_AXIS));
        violationsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return new JScrollPane(violationsPanel);
    }

    private JPanel createLegendPanel() {
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        legendPanel.setBorder(BorderFactory.createTitledBorder("Legend"));

        legendPanel.add(createLegendItem("Long-lived Branch", Color.BLUE, true));
        legendPanel.add(createLegendItem("Feature Branch", new Color(66, 133, 244), false));
        legendPanel.add(createLegendItem("Release Branch", new Color(52, 168, 83), false));
        legendPanel.add(createLegendItem("Hotfix Branch", new Color(234, 67, 53), false));
        legendPanel.add(createLegendItem("Current", new Color(251, 140, 0), true));

        return legendPanel;
    }

    private JPanel createLegendItem(String label, Color color, boolean filled) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JLabel iconLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (filled) {
                    g2d.setColor(color);
                    g2d.fillOval(2, 2, 12, 12);
                } else {
                    g2d.setColor(color);
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawOval(2, 2, 12, 12);
                }
            }
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(16, 16);
            }
        };
        item.add(iconLabel);
        item.add(new JLabel(label));
        return item;
    }

    public void refresh() {
        WorkflowState state = workflowEngine.getCurrentState();
        updateHeader(state);
        updateStats(state);
        updateSuggestions(state);
        updateBranches(state);
        updateViolations(state);
        updateWorkflowSteps(state);
        if (workflowGraphPanel != null) {
            workflowGraphPanel.refresh();
        }
    }

    private void updateHeader(WorkflowState state) {
        WorkflowType type = state.getWorkflowType();
        workflowNameLabel.setText(type.getDisplayName() + " - " + type.getDescription());

        String currentBranch = state.getCurrentBranch();
        BranchType branchType = state.getCurrentBranchType();
        if (currentBranch != null) {
            currentBranchLabel.setText(currentBranch + " (" + branchType.getName() + ")");
        } else {
            currentBranchLabel.setText("-");
        }

        updateStatusIndicator(state);
    }

    private void updateStatusIndicator(WorkflowState state) {
        ViolationSeverity severity = state.getOverallStatus();
        String statusText;
        Color statusColor;

        switch (severity) {
            case ERROR -> {
                statusText = "ERRORS";
                statusColor = new Color(234, 67, 53);
            }
            case WARNING -> {
                statusText = "WARNINGS";
                statusColor = new Color(251, 140, 0);
            }
            default -> {
                statusText = "OK";
                statusColor = new Color(52, 168, 83);
            }
        }

        statusIndicatorLabel.setText(statusText);
        statusIndicatorLabel.setForeground(statusColor);
        statusIndicatorLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(statusColor, 2),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
    }

    private void updateStats(WorkflowState state) {
        setStatValue("activeFeatureBranches", String.valueOf(state.getActiveFeatureBranches()));
        setStatValue("activeReleaseBranches", String.valueOf(state.getActiveReleaseBranches()));
        setStatValue("activeHotfixBranches", String.valueOf(state.getActiveHotfixBranches()));
        setStatValue("aheadBy", String.valueOf(state.getAheadBy()));
        setStatValue("behindBy", String.valueOf(state.getBehindBy()));
        setStatValue("hasUncommittedChanges", state.hasUncommittedChanges() ? "Yes" : "No");
    }

    private void setStatValue(String name, String value) {
        for (Component c : getAllComponents(this)) {
            if (c instanceof JLabel label && name.equals(label.getName())) {
                label.setText(value);
                return;
            }
        }
    }

    private java.util.List<Component> getAllComponents(Container container) {
        java.util.List<Component> components = new java.util.ArrayList<>();
        for (Component c : container.getComponents()) {
            components.add(c);
            if (c instanceof Container) {
                components.addAll(getAllComponents((Container) c));
            }
        }
        return components;
    }

    private void updateSuggestions(WorkflowState state) {
        StringBuilder sb = new StringBuilder();
        List<String> actions = state.getNextSuggestedActions();

        if (actions.isEmpty()) {
            sb.append("No suggestions at this time.");
        } else {
            for (int i = 0; i < actions.size(); i++) {
                sb.append(i + 1).append(". ").append(actions.get(i)).append("\n");
                if (i < actions.size() - 1) {
                    sb.append("\n");
                }
            }
        }

        suggestionsArea.setText(sb.toString());
        suggestionsArea.setCaretPosition(0);
    }

    private void updateBranches(WorkflowState state) {
        branchesPanel.removeAll();

        Map<BranchType, List<String>> branchesByType = state.getBranchesByType();
        String currentBranch = state.getCurrentBranch();

        if (branchesByType.isEmpty()) {
            branchesPanel.add(new JLabel("No branches found"));
        } else {
            for (BranchType type : BranchType.values()) {
                List<String> branches = branchesByType.get(type);
                if (branches != null && !branches.isEmpty()) {
                    JPanel typePanel = new JPanel(new BorderLayout());
                    typePanel.setBorder(BorderFactory.createTitledBorder(
                            BorderFactory.createLineBorder(getBranchColor(type)),
                            type.getName() + " (" + type.getDescription() + ")",
                            TitledBorder.LEFT,
                            TitledBorder.TOP,
                            null,
                            getBranchColor(type)
                    ));

                    JPanel branchesListPanel = new JPanel();
                    branchesListPanel.setLayout(new BoxLayout(branchesListPanel, BoxLayout.Y_AXIS));

                    for (String branch : branches) {
                        JPanel branchItem = new JPanel(new BorderLayout(5, 0));
                        branchItem.setBorder(new EmptyBorder(3, 5, 3, 5));

                        JLabel branchLabel = new JLabel(branch);
                        boolean isCurrent = branch.equals(currentBranch);
                        if (isCurrent) {
                            branchLabel.setFont(branchLabel.getFont().deriveFont(Font.BOLD));
                            branchLabel.setForeground(new Color(251, 140, 0));
                            branchItem.add(new JLabel("> "), BorderLayout.WEST);
                        }

                        branchItem.add(branchLabel, BorderLayout.CENTER);
                        branchesListPanel.add(branchItem);
                    }

                    typePanel.add(branchesListPanel, BorderLayout.CENTER);
                    branchesPanel.add(typePanel);
                    branchesPanel.add(Box.createVerticalStrut(10));
                }
            }
        }

        branchesPanel.revalidate();
        branchesPanel.repaint();
    }

    private void updateViolations(WorkflowState state) {
        violationsPanel.removeAll();

        List<WorkflowViolation> violations = state.getCurrentViolations();

        if (violations.isEmpty()) {
            JLabel noViolations = new JLabel("No workflow violations detected");
            noViolations.setForeground(new Color(52, 168, 83));
            noViolations.setFont(noViolations.getFont().deriveFont(Font.BOLD, 14f));
            noViolations.setAlignmentX(Component.CENTER_ALIGNMENT);
            violationsPanel.add(Box.createVerticalStrut(20));
            violationsPanel.add(noViolations);
        } else {
            for (WorkflowViolation violation : violations) {
                violationsPanel.add(createViolationCard(violation));
                violationsPanel.add(Box.createVerticalStrut(5));
            }
        }

        violationsPanel.revalidate();
        violationsPanel.repaint();
    }

    private JPanel createViolationCard(WorkflowViolation violation) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBorder(BorderFactory.createLineBorder(getSeverityColor(violation.getSeverity()), 1));
        card.setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel severityLabel = new JLabel(violation.getSeverity().getDisplayName());
        severityLabel.setFont(severityLabel.getFont().deriveFont(Font.BOLD));
        severityLabel.setForeground(getSeverityColor(violation.getSeverity()));
        headerPanel.add(severityLabel, BorderLayout.WEST);

        JLabel ruleLabel = new JLabel("[" + violation.getRuleName() + "]");
        ruleLabel.setFont(ruleLabel.getFont().deriveFont(Font.ITALIC));
        ruleLabel.setForeground(Color.GRAY);
        headerPanel.add(ruleLabel, BorderLayout.EAST);

        card.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel messageLabel = new JLabel("<html><b>" + violation.getMessage() + "</b></html>");
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(messageLabel);

        if (violation.hasSuggestion()) {
            contentPanel.add(Box.createVerticalStrut(3));
            JLabel suggestionLabel = new JLabel("Suggestion: " + violation.getSuggestion());
            suggestionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            suggestionLabel.setForeground(new Color(66, 133, 244));
            contentPanel.add(suggestionLabel);
        }

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private void updateWorkflowSteps(WorkflowState state) {
        workflowStepsPanel.removeAll();

        List<String> steps = WorkflowGuide.getWorkflowSteps(state.getWorkflowType());

        JLabel titleLabel = new JLabel(state.getWorkflowType().getDisplayName() + " Workflow Steps");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        workflowStepsPanel.add(titleLabel);
        workflowStepsPanel.add(Box.createVerticalStrut(10));

        for (int i = 0; i < steps.size(); i++) {
            JPanel stepPanel = createStepPanel(i + 1, steps.get(i));
            stepPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            workflowStepsPanel.add(stepPanel);
            if (i < steps.size() - 1) {
                workflowStepsPanel.add(Box.createVerticalStrut(5));
            }
        }

        workflowStepsPanel.revalidate();
        workflowStepsPanel.repaint();
    }

    private JPanel createStepPanel(int stepNumber, String stepText) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBorder(new EmptyBorder(3, 3, 3, 3));

        JLabel numberLabel = new JLabel(String.valueOf(stepNumber));
        numberLabel.setOpaque(true);
        numberLabel.setBackground(new Color(66, 133, 244));
        numberLabel.setForeground(Color.WHITE);
        numberLabel.setFont(numberLabel.getFont().deriveFont(Font.BOLD));
        numberLabel.setHorizontalAlignment(SwingConstants.CENTER);
        numberLabel.setPreferredSize(new Dimension(24, 24));

        panel.add(numberLabel, BorderLayout.WEST);
        panel.add(new JLabel(stepText), BorderLayout.CENTER);

        return panel;
    }

    private Color getBranchColor(BranchType type) {
        return switch (type) {
            case MAIN, MASTER, DEVELOP -> Color.BLUE;
            case FEATURE -> new Color(66, 133, 244);
            case RELEASE -> new Color(52, 168, 83);
            case HOTFIX -> new Color(234, 67, 53);
            case BUGFIX -> new Color(251, 140, 0);
            case SUPPORT -> new Color(123, 31, 162);
            default -> Color.GRAY;
        };
    }

    private Color getSeverityColor(ViolationSeverity severity) {
        return switch (severity) {
            case ERROR -> new Color(234, 67, 53);
            case WARNING -> new Color(251, 140, 0);
            case INFO -> new Color(66, 133, 244);
        };
    }
}
