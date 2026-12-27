package impact.ui;

import impact.ProjectFixture;
import impact.model.MemberId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Drives the real window without showing it. Skipped on machines that have no screen. */
class MainWindowTest {

    @TempDir
    Path folder;

    private MainWindow window;

    @BeforeEach
    void openWindow() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        window = onSwingThread(MainWindow::new);
    }

    @AfterEach
    void closeWindow() throws Exception {
        if (window != null) {
            onSwingThread(() -> {
                window.dispose();
                return null;
            });
        }
    }

    private static <T> T onSwingThread(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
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

    private JButton button(String text) {
        return all(window.getContentPane(), JButton.class).stream()
                .filter(button -> text.equals(button.getText())).findFirst().orElseThrow();
    }

    private void loadShop() throws Exception {
        ProjectFixture.shop(folder);
        onSwingThread(() -> {
            window.openProject(folder);
            return null;
        });
        long deadline = System.currentTimeMillis() + 10_000;
        while (!onSwingThread(() -> button("Analyze impact").isEnabled())) {
            assertTrue(System.currentTimeMillis() < deadline, "project did not load");
            Thread.sleep(20);
        }
    }

    @Test
    void startsWithOnlyOpenEnabled() throws Exception {
        assertTrue(onSwingThread(() -> button("Open project...").isEnabled()));
        assertFalse(onSwingThread(() -> button("Analyze impact").isEnabled()));
        assertFalse(onSwingThread(() -> button("Export report...").isEnabled()));
    }

    @Test
    void showsImpactOfOneMethod() throws Exception {
        loadShop();
        onSwingThread(() -> {
            List<JComboBox> boxes = all(window.getContentPane(), JComboBox.class);
            boxes.get(0).setSelectedIndex(2); // Cart, Label, Price, Shop
            boxes.get(1).setSelectedItem(new MemberId("shop.Price", "currency()"));
            button("Analyze impact").doClick();
            JTable table = all(window.getContentPane(), JTable.class).get(0);
            assertEquals(1, table.getRowCount());
            assertEquals("shop.Cart", table.getValueAt(0, 0));
            table.setRowSelectionInterval(0, 0);
            assertTrue(all(window.getContentPane(), JTextArea.class).get(0).getText()
                    .contains("shop.Price#currency()"));
            assertTrue(button("Export report...").isEnabled());
            assertTrue(all(window.getContentPane(), JLabel.class).stream()
                    .anyMatch(label -> String.valueOf(label.getText()).startsWith("1 of 3 other types")));
            return null;
        });
    }
}
