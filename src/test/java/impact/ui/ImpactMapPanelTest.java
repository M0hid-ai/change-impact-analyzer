package impact.ui;

import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ImpactedType;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImpactMapPanelTest {

    private static final ImpactReport REPORT = new ImpactReport(ChangeTarget.ofType("shop.Price"), "Test", List.of(
            new ImpactedType("shop.Cart", 1, List.of("shop.Price#cents()", "shop.Cart#add(Price)")),
            new ImpactedType("shop.Shop", 2,
                    List.of("shop.Price#cents()", "shop.Cart#add(Price)", "shop.Shop#buy(int)"))), 4);

    private static boolean contains(BufferedImage image, int rgb) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x, y) == rgb) {
                    return true;
                }
            }
        }
        return false;
    }

    private static BufferedImage paint(ImpactMapPanel panel) {
        panel.setSize(500, 200);
        BufferedImage image = new BufferedImage(500, 200, BufferedImage.TYPE_INT_RGB);
        panel.paint(image.createGraphics());
        return image;
    }

    @Test
    void drawsChangeAndRisks() {
        ImpactMapPanel panel = new ImpactMapPanel();
        panel.show(REPORT);
        BufferedImage image = paint(panel);
        assertTrue(contains(image, RiskColors.CHANGED.getRGB()));
        for (ImpactedType type : REPORT.impacted()) {
            assertTrue(contains(image, RiskColors.of(type.risk()).getRGB()), type.name());
        }
        assertTrue(panel.getPreferredSize().width > 200);
    }

    /** A line from Price to Far passes the column of Near and must not cross out its name. */
    @Test
    void linesStayBehindBoxes() {
        ImpactedType near = new ImpactedType("Near", 1, List.of("Price", "Near"));
        ImpactedType far = new ImpactedType("Far", 2, List.of("Price#a()", "Price#b()", "Far"));
        ImpactMapPanel panel = new ImpactMapPanel();
        panel.show(new ImpactReport(ChangeTarget.ofType("Price"), "Test", List.of(near, far), 3));
        BufferedImage image = paint(panel);
        int red = RiskColors.of(near.risk()).getRGB();
        int middle = 24 + 14;
        int left = 0;
        while (image.getRGB(left, middle) != red) {
            left++;
        }
        assertEquals(java.awt.Color.WHITE.getRGB(), image.getRGB(left + 5, middle));
    }

    @Test
    void isBlankWithoutReport() {
        ImpactMapPanel panel = new ImpactMapPanel();
        panel.show(null);
        assertFalse(contains(paint(panel), RiskColors.CHANGED.getRGB()));
    }
}
