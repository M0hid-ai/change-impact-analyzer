package impact.ui;

import impact.model.ImpactedType;

import javax.swing.table.AbstractTableModel;
import java.util.List;

/** Shows impacted types as table rows. */
final class ImpactTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Type", "Risk", "Steps away"};

    private transient List<ImpactedType> rows = List.of();

    void show(List<ImpactedType> impacted) {
        rows = List.copyOf(impacted);
        fireTableDataChanged();
    }

    ImpactedType rowAt(int row) {
        return rows.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == 2 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        ImpactedType type = rows.get(row);
        return switch (column) {
            case 0 -> type.name();
            case 1 -> type.risk().name();
            default -> type.distance();
        };
    }
}
