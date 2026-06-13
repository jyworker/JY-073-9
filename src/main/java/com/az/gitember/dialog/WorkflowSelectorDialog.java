package com.az.gitember.dialog;

import com.az.gitember.data.workflow.BranchRule;
import com.az.gitember.data.workflow.WorkflowGuide;
import com.az.gitember.data.workflow.WorkflowTemplate;
import com.az.gitember.data.workflow.WorkflowTemplateFactory;
import com.az.gitember.data.workflow.WorkflowType;
import com.az.gitember.service.WorkflowEngineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class WorkflowSelectorDialog extends JDialog {

    private final WorkflowEngineService workflowEngine;
    private JComboBox<WorkflowType> workflowCombo;
    private JTextPane descriptionPane;
    private JPanel rulesPanel;
    private JPanel stepsPanel;
    private JButton okButton;
    private JButton cancelButton;
    private boolean confirmed = false;
    private WorkflowType selectedWorkflow;

    public WorkflowSelectorDialog(Frame parent, WorkflowEngineService workflowEngine) {
        super(parent, "Select Workflow Template", true);
        this.workflowEngine = workflowEngine;
        this.selectedWorkflow = workflowEngine.getWorkflowType();
        initializeUI();
        updateWorkflowDetails(selectedWorkflow);
    }

    private void initializeUI() {
        setSize(700, 600);
        setLocationRelativeTo(getOwner());
        setResizable(true);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(createSelectionPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Description", createDescriptionPanel());
        tabbedPane.addTab("Branch Rules", createRulesPanel());
        tabbedPane.addTab("Workflow Steps", createStepsPanel());
        add(tabbedPane, BorderLayout.CENTER);

        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Workflow Template"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Select Workflow:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        DefaultComboBoxModel<WorkflowType> model = new DefaultComboBoxModel<>();
        for (WorkflowType type : WorkflowType.values()) {
            if (type.isSelectable()) {
                model.addElement(type);
            }
        }
        workflowCombo = new JComboBox<>(model);
        workflowCombo.setSelectedItem(selectedWorkflow);
        workflowCombo.setRenderer(new WorkflowTypeRenderer());
        workflowCombo.addActionListener(e -> {
            WorkflowType selected = (WorkflowType) workflowCombo.getSelectedItem();
            if (selected != null) {
                updateWorkflowDetails(selected);
            }
        });
        panel.add(workflowCombo, gbc);

        return panel;
    }

    private JPanel createDescriptionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        descriptionPane = new JTextPane();
        descriptionPane.setContentType("text/html");
        descriptionPane.setEditable(false);
        descriptionPane.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        descriptionPane.setBorder(new EmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(descriptionPane);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JScrollPane createRulesPanel() {
        rulesPanel = new JPanel();
        rulesPanel.setLayout(new BoxLayout(rulesPanel, BoxLayout.Y_AXIS));
        rulesPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return new JScrollPane(rulesPanel);
    }

    private JScrollPane createStepsPanel() {
        stepsPanel = new JPanel();
        stepsPanel.setLayout(new BoxLayout(stepsPanel, BoxLayout.Y_AXIS));
        stepsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return new JScrollPane(stepsPanel);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        okButton = new JButton("Apply Workflow");
        okButton.setFont(okButton.getFont().deriveFont(Font.BOLD));
        okButton.addActionListener(e -> {
            WorkflowType selected = (WorkflowType) workflowCombo.getSelectedItem();
            if (selected != null) {
                selectedWorkflow = selected;
                confirmed = true;
                workflowEngine.setWorkflowType(selectedWorkflow);
                dispose();
            }
        });

        panel.add(cancelButton);
        panel.add(okButton);

        return panel;
    }

    private void updateWorkflowDetails(WorkflowType type) {
        updateDescription(type);
        updateRules(type);
        updateSteps(type);
    }

    private void updateDescription(WorkflowType type) {
        String description = switch (type) {
            case GIT_FLOW -> getGitFlowDescription();
            case GITHUB_FLOW -> getGitHubFlowDescription();
            case TRUNK_BASED -> getTrunkBasedDescription();
            case CUSTOM -> "<html><body><h2>Custom Workflow</h2><p>Define your own workflow rules.</p></body></html>";
            case NONE -> "<html><body><h2>No Workflow</h2><p>No workflow constraints will be applied.</p></body></html>";
        };
        descriptionPane.setText(description);
        descriptionPane.setCaretPosition(0);
    }

    private String getGitFlowDescription() {
        return """
                <html><body style="font-family: sans-serif;">
                <h2 style="color: #1a73e8;">GitFlow</h2>
                <p><b>Best for:</b> Projects with scheduled release cycles</p>
                
                <h3>Overview</h3>
                <p>GitFlow is a branching model that uses two main branches with infinite lifetime:</p>
                <ul>
                <li><b>main/master</b> - Contains production-ready code</li>
                <li><b>develop</b> - Integration branch for features</li>
                </ul>
                
                <h3>Supporting Branches</h3>
                <ul>
                <li><b>feature/*</b> - Created from develop, merged back to develop</li>
                <li><b>release/*</b> - Created from develop, merged to main and develop</li>
                <li><b>hotfix/*</b> - Created from main, merged to main and develop</li>
                </ul>
                
                <h3>Advantages</h3>
                <ul>
                <li>Clear separation of production, development, and release code</li>
                <li>Parallel development of multiple features</li>
                <li>Easy hotfixes without interrupting development</li>
                <li>Well-defined release process</li>
                </ul>
                
                <h3>Considerations</h3>
                <ul>
                <li>More complex than other workflows</li>
                <li>Best for scheduled releases, not continuous deployment</li>
                <li>Requires discipline to follow the process</li>
                </ul>
                </body></html>
                """;
    }

    private String getGitHubFlowDescription() {
        return """
                <html><body style="font-family: sans-serif;">
                <h2 style="color: #24292e;">GitHub Flow</h2>
                <p><b>Best for:</b> Projects with continuous deployment</p>
                
                <h3>Overview</h3>
                <p>GitHub Flow is a lightweight, branch-based workflow focused on simplicity and speed:</p>
                <ul>
                <li><b>main</b> - Always deployable, production-ready code</li>
                <li><b>feature/*</b> - Short-lived branches for all changes</li>
                </ul>
                
                <h3>Core Principles</h3>
                <ol>
                <li>Anything in the 'main' branch is deployable</li>
                <li>Create descriptive feature branches from main</li>
                <li>Commit early and often to your feature branch</li>
                <li>Push your branch and open a Pull Request early</li>
                <li>Review and discuss code before merging</li>
                <li>After review and CI, merge to main</li>
                <li>Deploy immediately after merging</li>
                </ol>
                
                <h3>Advantages</h3>
                <ul>
                <li>Simple and easy to learn</li>
                <li>Fast feedback and iteration</li>
                <li>Encourages small, focused changes</li>
                <li>Works well with continuous deployment</li>
                </ul>
                
                <h3>Considerations</h3>
                <ul>
                <li>Requires strong CI/CD practices</li>
                <li>Feature flags for incomplete work</li>
                <li>Not ideal for multiple version support</li>
                </ul>
                </body></html>
                """;
    }

    private String getTrunkBasedDescription() {
        return """
                <html><body style="font-family: sans-serif;">
                <h2 style="color: #34a853;">Trunk-Based Development</h2>
                <p><b>Best for:</b> High-performing teams with continuous integration</p>
                
                <h3>Overview</h3>
                <p>Trunk-Based Development emphasizes small, frequent commits directly to the main branch (trunk):</p>
                <ul>
                <li><b>main/trunk</b> - Single long-lived branch, always stable</li>
                <li><b>Short-lived feature branches</b> - Optional, for larger changes</li>
                </ul>
                
                <h3>Key Practices</h3>
                <ol>
                <li>Small, atomic commits pushed frequently</li>
                <li>CI must pass on every commit</li>
                <li>Feature flags hide incomplete work</li>
                <li>Short-lived branches (hours/days) when needed</li>
                <li>Everyone commits to trunk at least daily</li>
                <li>Code review before or after merge</li>
                <li>Release from trunk at any time</li>
                </ol>
                
                <h3>Advantages</h3>
                <ul>
                <li>Minimizes merge conflicts</li>
                <li>Fastest feedback cycle</li>
                <li>Always ready to release</li>
                <li>Reduces integration problems</li>
                <li>Highest throughput</li>
                </ul>
                
                <h3>Considerations</h3>
                <ul>
                <li>Requires excellent CI/CD infrastructure</li>
                <li>Needs comprehensive test suite</li>
                <li>Discipline to keep commits small</li>
                <li>Feature flag management</li>
                </ul>
                </body></html>
                """;
    }

    private void updateRules(WorkflowType type) {
        rulesPanel.removeAll();

        if (type == WorkflowType.NONE) {
            JLabel label = new JLabel("No workflow rules enforced");
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            rulesPanel.add(Box.createVerticalStrut(20));
            rulesPanel.add(label);
        } else {
            WorkflowTemplate template = WorkflowTemplateFactory.createTemplate(type);
            List<BranchRule> rules = template.getBranchRules();

            for (BranchRule rule : rules) {
                rulesPanel.add(createRuleCard(rule));
                rulesPanel.add(Box.createVerticalStrut(10));
            }
        }

        rulesPanel.revalidate();
        rulesPanel.repaint();
    }

    private JPanel createRuleCard(BranchRule rule) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(66, 133, 244)),
                rule.getBranchType().getName().toUpperCase() + " Branch",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                null,
                new Color(66, 133, 244)
        ));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(5, 10, 5, 10));

        content.add(createInfoRow("Pattern:", rule.getNamingPattern().pattern()));
        content.add(createInfoRow("Example:", rule.getNamingExample()));
        content.add(createInfoRow("Description:", rule.getDescription()));

        StringBuilder parents = new StringBuilder();
        rule.getAllowedParentTypes().forEach(p -> {
            if (!parents.isEmpty()) parents.append(", ");
            parents.append(p.getName());
        });
        content.add(createInfoRow("Allowed Parents:", parents.toString()));

        content.add(createInfoRow("Direct Commits:", rule.isAllowsDirectCommits() ? "Allowed" : "Not Recommended"));
        content.add(createInfoRow("Requires PR:", rule.isRequiresPullRequest() ? "Yes" : "No"));

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(labelComponent.getFont().deriveFont(Font.BOLD));
        labelComponent.setPreferredSize(new Dimension(120, labelComponent.getPreferredSize().height));

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        row.add(labelComponent, BorderLayout.WEST);
        row.add(valueComponent, BorderLayout.CENTER);
        return row;
    }

    private void updateSteps(WorkflowType type) {
        stepsPanel.removeAll();

        List<String> steps = WorkflowGuide.getWorkflowSteps(type);

        JLabel titleLabel = new JLabel(type.getDisplayName() + " Workflow");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepsPanel.add(titleLabel);
        stepsPanel.add(Box.createVerticalStrut(15));

        for (int i = 0; i < steps.size(); i++) {
            stepsPanel.add(createStepItem(i + 1, steps.get(i)));
            stepsPanel.add(Box.createVerticalStrut(8));
        }

        stepsPanel.revalidate();
        stepsPanel.repaint();
    }

    private JPanel createStepItem(int number, String text) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(new EmptyBorder(3, 0, 3, 0));

        JLabel numberLabel = new JLabel(String.valueOf(number));
        numberLabel.setOpaque(true);
        numberLabel.setBackground(new Color(66, 133, 244));
        numberLabel.setForeground(Color.WHITE);
        numberLabel.setFont(numberLabel.getFont().deriveFont(Font.BOLD));
        numberLabel.setHorizontalAlignment(SwingConstants.CENTER);
        numberLabel.setPreferredSize(new Dimension(28, 28));

        panel.add(numberLabel, BorderLayout.WEST);
        panel.add(new JLabel(text), BorderLayout.CENTER);

        return panel;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public WorkflowType getSelectedWorkflow() {
        return selectedWorkflow;
    }

    private static class WorkflowTypeRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof WorkflowType type) {
                setText(type.getDisplayName() + " - " + type.getDescription());
            }
            return this;
        }
    }
}
