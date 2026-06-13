package com.az.gitember.ui;

import com.az.gitember.data.workflow.BranchType;
import com.az.gitember.data.workflow.WorkflowState;
import com.az.gitember.data.workflow.WorkflowType;
import com.az.gitember.service.WorkflowEngineService;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WorkflowGraphPanel extends JPanel {

    private static final Color COLOR_MAIN = new Color(0x1A73E8);
    private static final Color COLOR_DEVELOP = new Color(0x34A853);
    private static final Color COLOR_FEATURE = new Color(0x4285F4);
    private static final Color COLOR_RELEASE = new Color(0x34A853);
    private static final Color COLOR_HOTFIX = new Color(0xEA4335);
    private static final Color COLOR_BUGFIX = new Color(0xFB8C00);
    private static final Color COLOR_CURRENT = new Color(0xFB8C00);
    private static final Color COLOR_TEXT = Color.WHITE;
    private static final Color COLOR_DASHED_TEXT = new Color(0x666666);
    private static final Color COLOR_BG = new Color(0xFAFAFA);
    private static final Color COLOR_ARROW = new Color(0x999999);
    private static final Color COLOR_TITLE = new Color(0x333333);

    private static final int BOX_W = 130;
    private static final int BOX_H = 60;
    private static final int ARROW_HEAD = 10;
    private static final float[] DASH_PATTERN = {6f, 4f};

    private final WorkflowEngineService workflowEngine;
    private WorkflowState currentState;

    public WorkflowGraphPanel(WorkflowEngineService workflowEngine) {
        this.workflowEngine = workflowEngine;
        setPreferredSize(new Dimension(560, 420));
        setBackground(COLOR_BG);
    }

    public void refresh() {
        currentState = workflowEngine.getCurrentState();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        if (currentState == null || !workflowEngine.hasWorkflow()) {
            drawEmptyState(g2);
            g2.dispose();
            return;
        }

        drawTitle(g2);

        WorkflowType type = currentState.getWorkflowType();
        List<BoxInfo> boxes = buildBoxes(type);
        layoutBoxes(boxes, type);
        drawArrows(g2, boxes, type);

        for (BoxInfo box : boxes) {
            drawBox(g2, box);
        }

        g2.dispose();
    }

    private void drawEmptyState(Graphics2D g2) {
        g2.setColor(COLOR_DASHED_TEXT);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14f));
        FontMetrics fm = g2.getFontMetrics();
        String text = "No workflow configured";
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, y);
    }

    private void drawTitle(Graphics2D g2) {
        g2.setColor(COLOR_TITLE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16f));
        FontMetrics fm = g2.getFontMetrics();
        String title = currentState.getWorkflowType().getDisplayName() + " Workflow";
        int x = (getWidth() - fm.stringWidth(title)) / 2;
        g2.drawString(title, x, 30);
    }

    private List<BoxInfo> buildBoxes(WorkflowType type) {
        List<BoxInfo> boxes = new ArrayList<>();
        Map<BranchType, List<String>> byType = currentState.getBranchesByType();

        switch (type) {
            case GIT_FLOW -> {
                BranchType mainType = resolveMainType(byType);
                boxes.add(createBox(mainType, byType));
                boxes.add(createBox(BranchType.DEVELOP, byType));
                boxes.add(createBox(BranchType.FEATURE, byType));
                boxes.add(createBox(BranchType.RELEASE, byType));
                boxes.add(createBox(BranchType.HOTFIX, byType));
            }
            case GITHUB_FLOW -> {
                BranchType mainType = resolveMainType(byType);
                boxes.add(createBox(mainType, byType));
                boxes.add(createBox(BranchType.FEATURE, byType));
                boxes.add(createBox(BranchType.HOTFIX, byType));
                boxes.add(createBox(BranchType.BUGFIX, byType));
            }
            case TRUNK_BASED -> {
                BranchType mainType = resolveMainType(byType);
                boxes.add(createBox(mainType, byType));
                boxes.add(createBox(BranchType.FEATURE, byType));
            }
            default -> {
                BranchType mainType = resolveMainType(byType);
                boxes.add(createBox(mainType, byType));
                boxes.add(createBox(BranchType.DEVELOP, byType));
                boxes.add(createBox(BranchType.FEATURE, byType));
            }
        }

        return boxes;
    }

    private BranchType resolveMainType(Map<BranchType, List<String>> byType) {
        if (byType.containsKey(BranchType.MAIN) && !byType.get(BranchType.MAIN).isEmpty()) {
            return BranchType.MAIN;
        }
        if (byType.containsKey(BranchType.MASTER) && !byType.get(BranchType.MASTER).isEmpty()) {
            return BranchType.MASTER;
        }
        return BranchType.MAIN;
    }

    private BoxInfo createBox(BranchType type, Map<BranchType, List<String>> byType) {
        List<String> branches = byType.getOrDefault(type, List.of());
        boolean exists = !branches.isEmpty();
        int count = branches.size();
        boolean isCurrent = type == currentState.getCurrentBranchType();
        return new BoxInfo(type, exists, count, isCurrent);
    }

    private void layoutBoxes(List<BoxInfo> boxes, WorkflowType type) {
        int centerX = getWidth() / 2;
        int topY = 55;
        int rowGap = 100;
        int colGap = 150;

        switch (type) {
            case GIT_FLOW -> {
                if (boxes.size() >= 5) {
                    boxes.get(0).x = centerX - BOX_W / 2;
                    boxes.get(0).y = topY;

                    boxes.get(1).x = centerX - BOX_W / 2;
                    boxes.get(1).y = topY + rowGap;

                    int subY = topY + rowGap * 2;
                    int totalWidth = 3 * BOX_W + 2 * (colGap - BOX_W);
                    int startX = centerX - totalWidth / 2;
                    boxes.get(2).x = startX;
                    boxes.get(2).y = subY;
                    boxes.get(3).x = startX + colGap;
                    boxes.get(3).y = subY;
                    boxes.get(4).x = startX + colGap * 2;
                    boxes.get(4).y = subY;
                }
            }
            case GITHUB_FLOW -> {
                if (boxes.size() >= 4) {
                    boxes.get(0).x = centerX - BOX_W / 2;
                    boxes.get(0).y = topY;

                    int subY = topY + rowGap;
                    int totalWidth = 3 * BOX_W + 2 * (colGap - BOX_W);
                    int startX = centerX - totalWidth / 2;
                    boxes.get(1).x = startX;
                    boxes.get(1).y = subY;
                    boxes.get(2).x = startX + colGap;
                    boxes.get(2).y = subY;
                    boxes.get(3).x = startX + colGap * 2;
                    boxes.get(3).y = subY;
                }
            }
            case TRUNK_BASED -> {
                if (boxes.size() >= 2) {
                    boxes.get(0).x = centerX - BOX_W / 2;
                    boxes.get(0).y = topY;

                    boxes.get(1).x = centerX - BOX_W / 2;
                    boxes.get(1).y = topY + rowGap;
                }
            }
            default -> {
                for (int i = 0; i < boxes.size(); i++) {
                    boxes.get(i).x = centerX - BOX_W / 2;
                    boxes.get(i).y = topY + i * rowGap;
                }
            }
        }
    }

    private void drawArrows(Graphics2D g2, List<BoxInfo> boxes, WorkflowType type) {
        g2.setColor(COLOR_ARROW);
        g2.setStroke(new BasicStroke(1.5f));

        switch (type) {
            case GIT_FLOW -> {
                if (boxes.size() >= 5) {
                    BoxInfo main = boxes.get(0);
                    BoxInfo develop = boxes.get(1);
                    BoxInfo feature = boxes.get(2);
                    BoxInfo release = boxes.get(3);
                    BoxInfo hotfix = boxes.get(4);

                    drawArrow(g2, centerBottom(develop), centerTop(main));
                    drawArrow(g2, centerBottom(feature), centerTop(develop));
                    drawArrow(g2, centerBottom(release), centerTop(main));
                    drawArrow(g2, rightTop(release), leftBottom(develop));
                    drawArrow(g2, centerBottom(hotfix), centerTop(main));
                    drawArrow(g2, leftTop(hotfix), rightBottom(develop));
                }
            }
            case GITHUB_FLOW -> {
                if (boxes.size() >= 4) {
                    BoxInfo main = boxes.get(0);
                    for (int i = 1; i < 4; i++) {
                        drawArrow(g2, centerBottom(boxes.get(i)), centerTop(main));
                    }
                }
            }
            case TRUNK_BASED -> {
                if (boxes.size() >= 2) {
                    drawArrow(g2, centerBottom(boxes.get(1)), centerTop(boxes.get(0)));
                }
            }
            default -> {
                for (int i = 1; i < boxes.size(); i++) {
                    drawArrow(g2, centerBottom(boxes.get(i)), centerTop(boxes.get(i - 1)));
                }
            }
        }
    }

    private Point centerTop(BoxInfo b) {
        return new Point(b.x + BOX_W / 2, b.y);
    }

    private Point centerBottom(BoxInfo b) {
        return new Point(b.x + BOX_W / 2, b.y + BOX_H);
    }

    private Point leftTop(BoxInfo b) {
        return new Point(b.x, b.y);
    }

    private Point rightTop(BoxInfo b) {
        return new Point(b.x + BOX_W, b.y);
    }

    private Point leftBottom(BoxInfo b) {
        return new Point(b.x, b.y + BOX_H);
    }

    private Point rightBottom(BoxInfo b) {
        return new Point(b.x + BOX_W, b.y + BOX_H);
    }

    private void drawArrow(Graphics2D g2, Point from, Point to) {
        int dx = to.x - from.x;
        int dy = to.y - from.y;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 1) return;

        double ux = dx / len;
        double uy = dy / len;

        int tipX = to.x;
        int tipY = to.y;
        int baseX = (int) (to.x - ux * ARROW_HEAD);
        int baseY = (int) (to.y - uy * ARROW_HEAD);

        g2.drawLine(from.x, from.y, baseX, baseY);

        GeneralPath arrowHead = new GeneralPath();
        arrowHead.moveTo(tipX, tipY);
        arrowHead.lineTo(
                (int) (baseX - uy * ARROW_HEAD * 0.5),
                (int) (baseY + ux * ARROW_HEAD * 0.5)
        );
        arrowHead.lineTo(
                (int) (baseX + uy * ARROW_HEAD * 0.5),
                (int) (baseY - ux * ARROW_HEAD * 0.5)
        );
        arrowHead.closePath();
        g2.fill(arrowHead);
    }

    private void drawBox(Graphics2D g2, BoxInfo box) {
        Color baseColor = getColorForType(box.type);

        if (box.exists) {
            g2.setColor(baseColor);
            g2.fillRoundRect(box.x, box.y, BOX_W, BOX_H, 8, 8);
        } else {
            g2.setColor(COLOR_BG);
            g2.fillRoundRect(box.x, box.y, BOX_W, BOX_H, 8, 8);
            g2.setColor(baseColor);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, DASH_PATTERN, 0f));
            g2.drawRoundRect(box.x, box.y, BOX_W, BOX_H, 8, 8);
            g2.setStroke(new BasicStroke(1.5f));
        }

        if (box.isCurrent) {
            g2.setColor(COLOR_CURRENT);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(box.x - 1, box.y - 1, BOX_W + 2, BOX_H + 2, 9, 9);
            g2.setStroke(new BasicStroke(1.5f));
        }

        Font originalFont = g2.getFont();
        Font labelFont = originalFont.deriveFont(Font.BOLD, 13f);
        Font countFont = originalFont.deriveFont(Font.PLAIN, 11f);
        g2.setFont(labelFont);
        FontMetrics labelFm = g2.getFontMetrics();

        String label = box.type.getName();
        int labelX = box.x + (BOX_W - labelFm.stringWidth(label)) / 2;
        int labelY = box.y + BOX_H / 2 - 4;

        g2.setColor(box.exists ? COLOR_TEXT : baseColor);
        g2.drawString(label, labelX, labelY);

        g2.setFont(countFont);
        FontMetrics countFm = g2.getFontMetrics();
        String countText = box.exists ? box.count + (box.count == 1 ? " branch" : " branches") : "not present";
        int countX = box.x + (BOX_W - countFm.stringWidth(countText)) / 2;
        int countY = box.y + BOX_H / 2 + 14;

        g2.setColor(box.exists ? new Color(0xDDDDDD) : COLOR_DASHED_TEXT);
        g2.drawString(countText, countX, countY);

        g2.setFont(originalFont);
    }

    private Color getColorForType(BranchType type) {
        return switch (type) {
            case MAIN, MASTER -> COLOR_MAIN;
            case DEVELOP -> COLOR_DEVELOP;
            case FEATURE -> COLOR_FEATURE;
            case RELEASE -> COLOR_RELEASE;
            case HOTFIX -> COLOR_HOTFIX;
            case BUGFIX -> COLOR_BUGFIX;
            default -> COLOR_DASHED_TEXT;
        };
    }

    private static class BoxInfo {
        final BranchType type;
        final boolean exists;
        final int count;
        final boolean isCurrent;
        int x;
        int y;

        BoxInfo(BranchType type, boolean exists, int count, boolean isCurrent) {
            this.type = type;
            this.exists = exists;
            this.count = count;
            this.isCurrent = isCurrent;
        }
    }
}
