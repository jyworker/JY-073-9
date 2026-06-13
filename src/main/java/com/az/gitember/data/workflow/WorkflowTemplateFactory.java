package com.az.gitember.data.workflow;

public class WorkflowTemplateFactory {

    private WorkflowTemplateFactory() {
    }

    public static WorkflowTemplate createTemplate(WorkflowType type) {
        return switch (type) {
            case GIT_FLOW -> new GitFlowWorkflow();
            case GITHUB_FLOW -> new GitHubFlowWorkflow();
            case TRUNK_BASED -> new TrunkBasedWorkflow();
            case NONE -> new NoneWorkflow();
            case CUSTOM -> throw new IllegalArgumentException("Custom workflow requires explicit configuration");
        };
    }

    public static WorkflowTemplate createDefault() {
        return new NoneWorkflow();
    }
}
