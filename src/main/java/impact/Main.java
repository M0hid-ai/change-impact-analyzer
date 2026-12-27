package impact;

import impact.cli.CommandLineApp;
import impact.ui.MainWindow;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point: opens the desktop app, or runs a command when arguments are given. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            int exitCode = new CommandLineApp(System.out, System.err).run(args);
            System.exit(exitCode);
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
                System.err.println("Using the default look: " + e.getMessage());
            }
            new MainWindow().setVisible(true);
        });
    }
}
