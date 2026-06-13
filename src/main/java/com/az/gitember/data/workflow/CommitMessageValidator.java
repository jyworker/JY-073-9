package com.az.gitember.data.workflow;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CommitMessageValidator {

    private static final int MIN_SUBJECT_LENGTH = 3;
    private static final int MAX_SUBJECT_LENGTH = 72;
    private static final Pattern CONVENTIONAL_COMMIT_PATTERN = Pattern.compile(
            "^(feat|fix|docs|style|refactor|perf|test|chore|build|ci|revert)(\\([a-zA-Z0-9._-]+\\))?!?:\\s.+$"
    );

    private boolean enforceConventionalCommits;
    private int maxSubjectLength;
    private boolean requireBody;

    public CommitMessageValidator() {
        this.enforceConventionalCommits = false;
        this.maxSubjectLength = MAX_SUBJECT_LENGTH;
        this.requireBody = false;
    }

    public CommitMessageValidator(boolean enforceConventionalCommits, int maxSubjectLength, boolean requireBody) {
        this.enforceConventionalCommits = enforceConventionalCommits;
        this.maxSubjectLength = maxSubjectLength;
        this.requireBody = requireBody;
    }

    public List<WorkflowViolation> validate(String commitMessage) {
        List<WorkflowViolation> violations = new ArrayList<>();

        if (commitMessage == null || commitMessage.isBlank()) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.ERROR,
                    "commit-empty",
                    "Commit message cannot be empty",
                    "Provide a clear, descriptive commit message"
            ));
            return violations;
        }

        String subject = getSubject(commitMessage);

        validateSubjectLength(subject, violations);
        validateSubjectCapitalization(subject, violations);
        validateSubjectNoPeriod(subject, violations);

        if (enforceConventionalCommits) {
            validateConventionalCommit(subject, violations);
        }

        if (requireBody) {
            validateBodyPresence(commitMessage, violations);
        }

        return violations;
    }

    private String getSubject(String commitMessage) {
        int newlineIndex = commitMessage.indexOf('\n');
        if (newlineIndex == -1) {
            return commitMessage.trim();
        }
        return commitMessage.substring(0, newlineIndex).trim();
    }

    private void validateSubjectLength(String subject, List<WorkflowViolation> violations) {
        if (subject.length() < MIN_SUBJECT_LENGTH) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.ERROR,
                    "commit-subject-too-short",
                    "Commit subject is too short",
                    "Provide a descriptive subject (at least " + MIN_SUBJECT_LENGTH + " characters)"
            ));
        }

        if (subject.length() > maxSubjectLength) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.WARNING,
                    "commit-subject-too-long",
                    "Commit subject exceeds recommended length (" + subject.length() + "/" + maxSubjectLength + " chars)",
                    "Consider using the body for additional details"
            ));
        }
    }

    private void validateSubjectCapitalization(String subject, List<WorkflowViolation> violations) {
        if (!subject.isEmpty() && Character.isLowerCase(subject.charAt(0))) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "commit-subject-capitalization",
                    "Commit subject should start with a capital letter",
                    "Capitalize the first word of the commit subject"
            ));
        }
    }

    private void validateSubjectNoPeriod(String subject, List<WorkflowViolation> violations) {
        if (subject.endsWith(".")) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.INFO,
                    "commit-subject-period",
                    "Commit subject should not end with a period",
                    "Remove the trailing period from the commit subject"
            ));
        }
    }

    private void validateConventionalCommit(String subject, List<WorkflowViolation> violations) {
        if (!CONVENTIONAL_COMMIT_PATTERN.matcher(subject).matches()) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.WARNING,
                    "commit-not-conventional",
                    "Commit message does not follow Conventional Commits format",
                    "Use format: <type>(<scope>): <description>. Types: feat, fix, docs, style, refactor, perf, test, chore, build, ci, revert"
            ));
        }
    }

    private void validateBodyPresence(String commitMessage, List<WorkflowViolation> violations) {
        String[] lines = commitMessage.split("\n");
        if (lines.length < 3 || lines[1].trim().isEmpty()) {
            violations.add(new WorkflowViolation(
                    ViolationSeverity.WARNING,
                    "commit-no-body",
                    "Commit should include a body explaining the changes",
                    "Add a blank line after the subject, then describe why and how the changes were made"
            ));
        }
    }

    public boolean isEnforceConventionalCommits() {
        return enforceConventionalCommits;
    }

    public void setEnforceConventionalCommits(boolean enforceConventionalCommits) {
        this.enforceConventionalCommits = enforceConventionalCommits;
    }

    public int getMaxSubjectLength() {
        return maxSubjectLength;
    }

    public void setMaxSubjectLength(int maxSubjectLength) {
        this.maxSubjectLength = maxSubjectLength;
    }

    public boolean isRequireBody() {
        return requireBody;
    }

    public void setRequireBody(boolean requireBody) {
        this.requireBody = requireBody;
    }
}
