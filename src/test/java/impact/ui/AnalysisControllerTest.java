package impact.ui;

import impact.ProjectFixture;
import impact.analysis.DirectImpactStrategy;
import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.report.CsvReportWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AnalysisControllerTest {

    @TempDir
    Path folder;

    private final AnalysisController controller = new AnalysisController();

    @Test
    void opensAnalysesAndExports() throws Exception {
        assertEquals(4, controller.open(ProjectFixture.shop(folder).root()).types().size());
        ImpactReport report = controller.analyze(ChangeTarget.ofType("shop.Cart"), new DirectImpactStrategy());
        assertEquals(report, controller.lastReport().orElseThrow());
        Path file = folder.resolve("report.csv");
        controller.export(file, new CsvReportWriter());
        assertTrue(Files.readString(file).contains("shop.Shop"));
    }

    @Test
    void openingAnotherProjectForgetsTheOldReport() throws Exception {
        controller.open(ProjectFixture.shop(folder).root());
        controller.analyze(ChangeTarget.ofType("shop.Cart"), new DirectImpactStrategy());
        controller.open(folder);
        assertTrue(controller.lastReport().isEmpty());
    }

    @Test
    void guardsTheOrderOfSteps() {
        assertThrows(IllegalStateException.class,
                () -> controller.analyze(ChangeTarget.ofType("A"), new DirectImpactStrategy()));
        assertThrows(IllegalStateException.class,
                () -> controller.export(folder.resolve("x.csv"), new CsvReportWriter()));
    }
}
