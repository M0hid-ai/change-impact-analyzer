import impact.model.TypeInfo;
import impact.ui.MainWindow;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saves pictures of the real window for the documents. Usage: Screenshots project type member folder */
public final class Screenshots {

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        MainWindow[] window = new MainWindow[1];
        SwingUtilities.invokeAndWait(() -> {
            window[0] = new MainWindow();
            window[0].setSize(980, 640);
            window[0].setVisible(true);
            window[0].openProject(Path.of(args[0]));
        });
        JButton analyze = all(window[0], JButton.class).stream()
                .filter(button -> "Analyze impact".equals(button.getText())).findFirst().orElseThrow();
        for (int i = 0; i < 200 && !analyze.isEnabled(); i++) {
            Thread.sleep(50);
        }
        SwingUtilities.invokeAndWait(() -> {
            List<JComboBox> boxes = all(window[0], JComboBox.class);
            select(boxes.get(0), args[1]);
            select(boxes.get(1), args[2]);
            analyze.doClick();
            all(window[0], JTable.class).get(0).setRowSelectionInterval(2, 2);
        });
        save(window[0], args[3] + "/window-table.png");
        SwingUtilities.invokeAndWait(() -> all(window[0], JTabbedPane.class).get(0).setSelectedIndex(1));
        save(window[0], args[3] + "/window-map.png");
        System.exit(0);
    }

    private static void select(JComboBox<?> box, String wanted) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Object item = box.getItemAt(i);
            String text = item instanceof TypeInfo type ? type.simpleName() : item.toString();
            if (text.endsWith(wanted)) {
                box.setSelectedIndex(i);
                return;
            }
        }
        throw new IllegalArgumentException("Not found: " + wanted);
    }

    private static void save(MainWindow window, String file) throws Exception {
        Thread.sleep(400);
        SwingUtilities.invokeAndWait(() -> {
            Component content = window.getContentPane();
            BufferedImage image = new BufferedImage(content.getWidth() * 2, content.getHeight() * 2,
                    BufferedImage.TYPE_INT_RGB);
            var graphics = image.createGraphics();
            graphics.scale(2, 2);
            content.paint(graphics);
            try {
                ImageIO.write(image, "png", new File(file));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        });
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
}
