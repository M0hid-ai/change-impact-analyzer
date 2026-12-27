package impact.ui;

import impact.model.ImpactReport;
import impact.model.ImpactedType;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Draws the change on the left and the affected types in columns, one column per dependency step. */
final class ImpactMapPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int BOX_HEIGHT = 28;
    private static final int ROW_GAP = 14;
    private static final int COLUMN_GAP = 70;
    private static final int MARGIN = 24;

    private transient ImpactReport report;

    ImpactMapPanel() {
        setBackground(Color.WHITE);
    }

    void show(ImpactReport newReport) {
        report = newReport;
        setPreferredSize(newReport == null ? new Dimension(0, 0) : contentSize());
        revalidate();
        repaint();
    }

    private Map<Integer, List<ImpactedType>> columns() {
        Map<Integer, List<ImpactedType>> columns = new TreeMap<>();
        report.impacted().forEach(type -> columns.computeIfAbsent(type.distance(), d -> new ArrayList<>()).add(type));
        return columns;
    }

    private Dimension contentSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        int width = MARGIN * 2 + boxWidth(metrics, report.change().type());
        int rows = 1;
        for (List<ImpactedType> column : columns().values()) {
            width += COLUMN_GAP + columnWidth(metrics, column);
            rows = Math.max(rows, column.size());
        }
        return new Dimension(width, MARGIN * 2 + rows * (BOX_HEIGHT + ROW_GAP));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (report == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        FontMetrics metrics = g.getFontMetrics();

        Map<String, Point> rightEdges = new HashMap<>();
        String changed = report.change().type();
        int changedWidth = boxWidth(metrics, changed);
        drawBox(g, changed, MARGIN, MARGIN, changedWidth, RiskColors.CHANGED);
        rightEdges.put(changed, new Point(MARGIN + changedWidth, MARGIN + BOX_HEIGHT / 2));

        int x = MARGIN + changedWidth + COLUMN_GAP;
        for (List<ImpactedType> column : columns().values()) {
            int width = columnWidth(metrics, column);
            int y = MARGIN;
            for (ImpactedType type : column) {
                Point from = rightEdges.getOrDefault(previousType(type), rightEdges.get(changed));
                g.setColor(new Color(0xA9B4BC));
                g.setStroke(new BasicStroke(1.3f));
                g.drawLine(from.x, from.y, x, y + BOX_HEIGHT / 2);
                drawBox(g, type.name(), x, y, width, RiskColors.of(type.risk()));
                rightEdges.put(type.name(), new Point(x + width, y + BOX_HEIGHT / 2));
                y += BOX_HEIGHT + ROW_GAP;
            }
            x += width + COLUMN_GAP;
        }
        g.dispose();
    }

    /** The last different type on the path, which is where the connecting line starts. */
    private static String previousType(ImpactedType type) {
        for (int i = type.path().size() - 1; i >= 0; i--) {
            String owner = type.path().get(i).split("#", 2)[0];
            if (!owner.equals(type.name())) {
                return owner;
            }
        }
        return "";
    }

    private static void drawBox(Graphics2D g, String name, int x, int y, int width, Color color) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, width, BOX_HEIGHT, 6, 6);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect(x, y, width, BOX_HEIGHT, 6, 6);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(simpleName(name), x + 10, y + (BOX_HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2);
    }

    private static int columnWidth(FontMetrics metrics, List<ImpactedType> column) {
        return column.stream().mapToInt(type -> boxWidth(metrics, type.name())).max().orElse(0);
    }

    private static int boxWidth(FontMetrics metrics, String name) {
        return metrics.stringWidth(simpleName(name)) + 20;
    }

    private static String simpleName(String name) {
        return name.substring(name.lastIndexOf('.') + 1);
    }
}
