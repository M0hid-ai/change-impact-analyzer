package impact.ui;

import impact.model.ImpactedType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImpactTableModelTest {

    @Test
    void showsOneRowPerType() {
        ImpactTableModel model = new ImpactTableModel();
        assertEquals(0, model.getRowCount());
        ImpactedType shop = new ImpactedType("Shop", 2, List.of("Price", "Cart", "Shop"));
        model.show(List.of(shop));
        assertEquals(1, model.getRowCount());
        assertEquals(shop, model.rowAt(0));
        assertEquals("Shop", model.getValueAt(0, 0));
        assertEquals("MEDIUM", model.getValueAt(0, 1));
        assertEquals(2, model.getValueAt(0, 2));
        assertEquals("Risk", model.getColumnName(1));
        assertEquals(3, model.getColumnCount());
        assertEquals(Integer.class, model.getColumnClass(2));
    }
}
