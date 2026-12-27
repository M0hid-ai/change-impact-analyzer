package impact.ui;

import impact.analysis.ImpactStrategy;
import impact.analysis.Strategies;
import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ImpactedType;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.RiskLevel;
import impact.model.TypeInfo;
import impact.report.ReportWriter;
import impact.report.ReportWriters;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** Desktop window: choose a project, choose a change, see what it may break. */
public final class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String WHOLE_TYPE = "(whole type)";

    private final transient AnalysisController controller = new AnalysisController();

    private final JButton openButton = new JButton("Open project...");
    private final JComboBox<TypeInfo> typeBox = new JComboBox<>();
    private final JComboBox<Object> memberBox = new JComboBox<>();
    private final JComboBox<ImpactStrategy> strategyBox = new JComboBox<>();
    private final JButton analyzeButton = new JButton("Analyze impact");
    private final JButton exportButton = new JButton("Export report...");
    private final JLabel status = new JLabel("Open a Java project folder to begin.");
    private final ImpactTableModel tableModel = new ImpactTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextArea explanation = new JTextArea(5, 40);
    private final ImpactMapPanel map = new ImpactMapPanel();

    public MainWindow() {
        super("Change Impact Analyzer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Strategies.all().forEach(strategyBox::addItem);
        strategyBox.setSelectedIndex(strategyBox.getItemCount() - 1);
        installRenderers();
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.NORTH);
        add(buildResults(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        connectActions();
        setProjectLoaded(false);
        setMinimumSize(new Dimension(760, 520));
        setSize(980, 680);
        setLocationRelativeTo(null);
    }

    private void installRenderers() {
        typeBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                Object text = value instanceof TypeInfo type ? type.name() : value;
                return super.getListCellRendererComponent(list, text, index, selected, focused);
            }
        });
        memberBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                Object text = value instanceof MemberId member ? member.signature() : value;
                return super.getListCellRendererComponent(list, text, index, selected, focused);
            }
        });
        strategyBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                Object text = value instanceof ImpactStrategy strategy ? strategy.displayName() : value;
                return super.getListCellRendererComponent(list, text, index, selected, focused);
            }
        });
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                Component cell = super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                if (!selected) {
                    cell.setForeground(RiskColors.of(RiskLevel.valueOf(String.valueOf(value))));
                }
                return cell;
            }
        });
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        addRow(form, 0, "What are you changing?", typeBox);
        addRow(form, 1, "Which part of it?", memberBox);
        addRow(form, 2, "How should it be traced?", strategyBox);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(openButton);
        buttons.add(analyzeButton);
        buttons.add(exportButton);
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 1;
        place.gridy = 3;
        place.anchor = GridBagConstraints.WEST;
        place.insets = new Insets(8, 0, 0, 0);
        form.add(buttons, place);
        return form;
    }

    private static void addRow(JPanel form, int row, String text, JComponent field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        GridBagConstraints place = new GridBagConstraints();
        place.gridy = row;
        place.insets = new Insets(4, 0, 4, 12);
        place.anchor = GridBagConstraints.WEST;
        form.add(label, place);
        place.gridx = 1;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = new Insets(4, 8, 4, 0);
        form.add(field, place);
    }

    private JComponent buildResults() {
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(520);
        explanation.setEditable(false);
        explanation.setFont(status.getFont());
        explanation.setLineWrap(true);
        explanation.setWrapStyleWord(true);
        explanation.setMargin(new Insets(8, 8, 8, 8));
        JSplitPane list = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(table), new JScrollPane(explanation));
        list.setResizeWeight(0.75);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Affected types", list);
        tabs.addTab("Impact map", new JScrollPane(map));
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        return tabs;
    }

    private JComponent buildStatusBar() {
        status.setBorder(BorderFactory.createEmptyBorder(8, 16, 10, 16));
        return status;
    }

    private void connectActions() {
        openButton.addActionListener(event -> chooseProject());
        typeBox.addActionListener(event -> fillMembers());
        analyzeButton.addActionListener(event -> analyze());
        exportButton.addActionListener(event -> export());
        table.getSelectionModel().addListSelectionListener(event -> explainSelection());
    }

    private void chooseProject() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Choose a Java project folder");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            openProject(chooser.getSelectedFile().toPath());
        }
    }

    /** Parses in the background so that the window stays responsive. */
    public void openProject(Path folder) {
        setProjectLoaded(false);
        openButton.setEnabled(false);
        status.setText("Reading " + folder + "...");
        new SwingWorker<ProjectModel, Void>() {
            @Override
            protected ProjectModel doInBackground() throws Exception {
                return controller.open(folder);
            }

            @Override
            protected void done() {
                openButton.setEnabled(true);
                try {
                    showProject(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    status.setText("The project could not be opened.");
                    showError(e.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void showProject(ProjectModel project) {
        typeBox.removeAllItems();
        project.types().forEach(typeBox::addItem);
        clearResults();
        setProjectLoaded(true);
        String summary = project.types().size() + " types and " + project.typeGraph().edgeCount()
                + " dependencies found.";
        status.setText(project.warnings().isEmpty() ? summary : summary + " " + project.warnings().size()
                + " compile error(s), so some dependencies may be missing.");
    }

    private void fillMembers() {
        memberBox.removeAllItems();
        memberBox.addItem(WHOLE_TYPE);
        if (typeBox.getSelectedItem() instanceof TypeInfo type) {
            type.members().forEach(memberBox::addItem);
        }
    }

    private void analyze() {
        if (!(typeBox.getSelectedItem() instanceof TypeInfo type)
                || !(strategyBox.getSelectedItem() instanceof ImpactStrategy strategy)) {
            return;
        }
        ChangeTarget change = memberBox.getSelectedItem() instanceof MemberId member
                ? ChangeTarget.ofMember(member) : ChangeTarget.ofType(type.name());
        ImpactReport report = controller.analyze(change, strategy);
        tableModel.show(report.impacted());
        map.show(report);
        exportButton.setEnabled(true);
        explanation.setText(report.impacted().isEmpty()
                ? "Nothing else in this project depends on it." : "Select a type to see why it is affected.");
        status.setText(String.format("%d of %d other types may be affected: %d high, %d medium, %d low risk.",
                report.impacted().size(), report.totalTypes() - 1, report.countAt(RiskLevel.HIGH),
                report.countAt(RiskLevel.MEDIUM), report.countAt(RiskLevel.LOW)));
    }

    private void explainSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            ImpactedType type = tableModel.rowAt(table.convertRowIndexToModel(row));
            explanation.setText("The change reaches this type through:\n" + String.join("\n  -> ", type.path()));
            explanation.setCaretPosition(0);
        }
    }

    private void export() {
        ReportWriter writer = (ReportWriter) JOptionPane.showInputDialog(this, "Report format", "Export report",
                JOptionPane.PLAIN_MESSAGE, null, formatChoices(), null);
        if (writer == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(Path.of("impact-report." + writer.format()).toFile());
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = chooser.getSelectedFile().toPath();
        if (file.toFile().exists() && JOptionPane.showConfirmDialog(this, "Replace " + file.getFileName() + "?",
                "Export report", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.export(file, writer);
            status.setText("Report saved to " + file);
        } catch (IOException e) {
            showError("The report could not be saved: " + e.getMessage());
        }
    }

    private static Object[] formatChoices() {
        return ReportWriters.all().toArray();
    }

    private void clearResults() {
        tableModel.show(List.of());
        map.show(null);
        explanation.setText("");
        exportButton.setEnabled(false);
    }

    private void setProjectLoaded(boolean loaded) {
        typeBox.setEnabled(loaded);
        memberBox.setEnabled(loaded);
        strategyBox.setEnabled(loaded);
        analyzeButton.setEnabled(loaded);
        exportButton.setEnabled(false);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Change Impact Analyzer", JOptionPane.ERROR_MESSAGE);
    }
}
