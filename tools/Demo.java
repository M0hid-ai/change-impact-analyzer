import impact.model.TypeInfo;
import impact.ui.MainWindow;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Plays a guided demo in the real window, with captions. Run it from the project folder.
 * Usage: Demo [folder for pictures of each step]
 */
public final class Demo {

    private static final double SCALE = 1.5;

    private final MainWindow window = new MainWindow();
    private final JWindow captionWindow = new JWindow(window);
    private final JLabel caption = new JLabel();
    private final File pictures;
    private Component highlighted;
    private int step;

    private Demo(File pictures) {
        this.pictures = pictures;
        window.setSize(860, 560);
        window.setAlwaysOnTop(true);
        window.setLocation(window.getX(), Math.max(20, window.getY() - 60));
        window.setGlassPane(new Marker());
        window.setVisible(true);
        window.getGlassPane().setVisible(true);
        caption.setOpaque(true);
        caption.setBackground(new Color(0x173A5E));
        caption.setForeground(Color.WHITE);
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        caption.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        captionWindow.add(caption);
        captionWindow.setAlwaysOnTop(true);
        captionWindow.setBounds(window.getX(), window.getY() + window.getHeight(), window.getWidth(), 86);
        captionWindow.setVisible(true);
    }

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        File pictures = args.length > 0 ? new File(args[0]) : null;
        Demo[] demo = new Demo[1];
        SwingUtilities.invokeAndWait(() -> demo[0] = new Demo(pictures));
        demo[0].play();
        System.exit(0);
    }

    private void play() throws Exception {
        open("samples/shop");
        say(4000, null, "This is a small online shop. We want to change how a percentage of a price is worked out. What could break?");
        choose("Price", "percent(int)", 2);
        say(4000, box(0), "Choose the class Price and its method percent.");
        analyze();
        say(4500, table(), "The tool warns about 3 of the 11 other types, the most urgent first.");
        selectRow("shop.ShopApp");
        say(5500, table(), "Select ShopApp to see why. The box below shows the chain of calls that reaches it.");
        tab(1);
        say(4500, null, "The impact map shows the same chain as a picture.");
        tab(0);
        choose("Price", "percent(int)", 0);
        analyze();
        say(5500, box(2), "The simple baseline looks at whole classes. It warns about 10 types, although most never use percent.");

        open("samples/bank");
        choose("TieredInterest", "yearlyInterest(long)", 0);
        analyze();
        say(5000, table(), "In a bank, the baseline finds only BankApp when we change an interest rule.");
        choose("TieredInterest", "yearlyInterest(long)", 2);
        analyze();
        say(6000, table(), "The method chain also finds SavingsAccount and YearEndJob, which use the rule through an interface.");
        tab(1);
        say(4500, null, "On the map: high risk is one step away, medium two, low three or more.");
        tab(0);

        open("samples/clinic");
        choose("Reminder", "textFor(Appointment)", 2);
        analyze();
        say(5000, table(), "Some changes are small. In a clinic, the tool finds only one type that uses the reminder text.");
        say(4000, null, "That is the Change Impact Analyzer: know what may break before you change it.");
    }

    private void open(String project) throws Exception {
        run(() -> {
            tableOf().clearSelection();
            window.openProject(Path.of(project));
        });
        String name = Path.of(project).getFileName() + ".";
        for (int i = 0; i < 200; i++) {
            boolean[] ready = new boolean[1];
            run(() -> ready[0] = button("Analyze impact").isEnabled()
                    && box(0).getItemAt(0) instanceof TypeInfo type && type.name().startsWith(name));
            if (ready[0]) {
                return;
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("Could not open " + project);
    }

    private void choose(String type, String member, int strategy) throws Exception {
        run(() -> {
            select(box(0), type);
            select(box(1), member);
            box(2).setSelectedIndex(strategy);
        });
    }

    private void analyze() throws Exception {
        run(() -> button("Analyze impact").doClick());
    }

    private void tab(int index) throws Exception {
        run(() -> all(window, JTabbedPane.class).get(0).setSelectedIndex(index));
    }

    private void selectRow(String type) throws Exception {
        run(() -> {
            JTable table = tableOf();
            for (int row = 0; row < table.getRowCount(); row++) {
                if (type.equals(table.getValueAt(row, 0))) {
                    table.setRowSelectionInterval(row, row);
                    return;
                }
            }
            throw new IllegalStateException("Not in the table: " + type);
        });
    }

    /** Shows a caption, marks a part of the window and waits. */
    private void say(int millis, Component part, String text) throws Exception {
        run(() -> {
            highlighted = part;
            caption.setText("<html>" + text + "</html>");
            window.repaint();
        });
        Thread.sleep(300);
        if (pictures != null) {
            run(() -> save(millis));
        }
        Thread.sleep(millis);
    }

    private void save(int millis) {
        Component content = window.getRootPane();
        int width = content.getWidth();
        int height = content.getHeight();
        BufferedImage image = new BufferedImage((int) (width * SCALE),
                (int) ((height + caption.getHeight()) * SCALE), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(caption.getBackground());
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.scale(SCALE, SCALE);
        content.paint(graphics);
        graphics.translate(0, height);
        caption.paint(graphics);
        graphics.dispose();
        try {
            pictures.mkdirs();
            ImageIO.write(image, "png", new File(pictures, "%02d-%d.png".formatted(++step, millis)));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private JComboBox<?> box(int index) {
        return all(window, JComboBox.class).get(index);
    }

    private JTable tableOf() {
        return all(window, JTable.class).get(0);
    }

    private Component table() {
        return tableOf().getParent().getParent();
    }

    private JButton button(String text) {
        return all(window, JButton.class).stream()
                .filter(button -> text.equals(button.getText())).findFirst().orElseThrow();
    }

    private static void select(JComboBox<?> box, String wanted) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Object item = box.getItemAt(i);
            String text = item instanceof TypeInfo type ? type.simpleName() : item.toString();
            if (text.equals(wanted) || text.endsWith("#" + wanted)) {
                box.setSelectedIndex(i);
                return;
            }
        }
        throw new IllegalArgumentException("Not found: " + wanted);
    }

    private static void run(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static <T extends Component> List<T> all(Container parent, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                found.add(type.cast(child));
            }
            if (child instanceof Container container) {
                found.addAll(all(container, type));
            }
        }
        return found;
    }

    /** Draws a frame around the part of the window that the caption is about. */
    private final class Marker extends JComponent {

        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics graphics) {
            if (highlighted == null || !highlighted.isShowing()) {
                return;
            }
            Rectangle area = SwingUtilities.convertRectangle(highlighted.getParent(), highlighted.getBounds(), this);
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setColor(new Color(0xF47230));
            pen.setStroke(new BasicStroke(3));
            pen.drawRoundRect(area.x - 4, area.y - 4, area.width + 8, area.height + 8, 10, 10);
            pen.dispose();
        }
    }
}
