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
import java.awt.Rectangle;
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
    /** Every second column sits lower, so a line that skips a column passes beside its boxes. */
    private static final int STAGGER = (BOX_HEIGHT + ROW_GAP) / 2;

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
        return new Dimension(width, MARGIN * 2 + STAGGER + rows * (BOX_HEIGHT + ROW_GAP));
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

        Map<String, Rectangle> boxes = layOut(g.getFontMetrics());
        g.setColor(new Color(0xA9B4BC));
        g.setStroke(new BasicStroke(1.3f));
        Rectangle changed = boxes.get(report.change().type());
        for (ImpactedType type : report.impacted()) {
            Rectangle from = boxes.getOrDefault(previousType(type), changed);
            Rectangle to = boxes.get(type.name());
            g.drawLine(from.x + from.width, from.y + BOX_HEIGHT / 2, to.x, to.y + BOX_HEIGHT / 2);
        }
        // Boxes come last so that no line runs through a name.
        drawBox(g, report.change().type(), changed, RiskColors.CHANGED);
        for (ImpactedType type : report.impacted()) {
            drawBox(g, type.name(), boxes.get(type.name()), RiskColors.of(type.risk()));
        }
        g.dispose();
    }

    private Map<String, Rectangle> layOut(FontMetrics metrics) {
        Map<String, Rectangle> boxes = new HashMap<>();
        String changed = report.change().type();
        boxes.put(changed, new Rectangle(MARGIN, MARGIN, boxWidth(metrics, changed), BOX_HEIGHT));
        int x = MARGIN + boxWidth(metrics, changed) + COLUMN_GAP;
        boolean lower = true;
        for (List<ImpactedType> column : columns().values()) {
            int width = columnWidth(metrics, column);
            int y = lower ? MARGIN + STAGGER : MARGIN;
            lower = !lower;
            for (ImpactedType type : column) {
                boxes.put(type.name(), new Rectangle(x, y, width, BOX_HEIGHT));
                y += BOX_HEIGHT + ROW_GAP;
            }
            x += width + COLUMN_GAP;
        }
        return boxes;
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

    private static void drawBox(Graphics2D g, String name, Rectangle box, Color color) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(box.x, box.y, box.width, box.height, 6, 6);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect(box.x, box.y, box.width, box.height, 6, 6);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(simpleName(name), box.x + 10, box.y + (box.height + metrics.getAscent() - metrics.getDescent()) / 2);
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
