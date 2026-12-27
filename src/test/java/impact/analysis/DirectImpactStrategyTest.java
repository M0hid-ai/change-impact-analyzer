package impact.analysis;

import impact.ProjectFixture;
import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.MemberId;
import impact.model.ProjectModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DirectImpactStrategyTest {

    @TempDir
    Path folder;

    private ProjectModel project;

    @BeforeEach
    void parse() {
        project = ProjectFixture.shop(folder).parse();
    }

    private ImpactReport analyze(ChangeTarget change) {
        return new DirectImpactStrategy().analyze(project, change);
    }

    @Test
    void stopsAfterOneStep() {
        ImpactReport report = analyze(ChangeTarget.ofType("shop.Cart"));
        assertEquals(Set.of("shop.Shop"), report.impactedNames());
        assertEquals("Direct dependents", report.strategy());
        assertEquals("direct", new DirectImpactStrategy().id());
    }

    @Test
    void ignoresWhichMemberChanges() {
        assertEquals(Set.of("shop.Cart", "shop.Shop"),
                analyze(ChangeTarget.ofMember(new MemberId("shop.Price", "currency()"))).impactedNames());
    }

    @Test
    void rejectsUnknownType() {
        assertThrows(IllegalArgumentException.class, () -> analyze(ChangeTarget.ofType("shop.Nothing")));
    }
}
