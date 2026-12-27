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

class ClassChainStrategyTest {

    @TempDir
    Path folder;

    private ProjectModel project;

    @BeforeEach
    void parse() {
        project = ProjectFixture.shop(folder).parse();
    }

    private ImpactReport analyze(ChangeTarget change) {
        return new ClassChainStrategy().analyze(project, change);
    }

    @Test
    void followsTheWholeChain() {
        new ProjectFixture(folder).file("shop/Mall.java",
                "package shop; public class Mall { int sell(Shop shop) { return shop.checkout(); } }");
        project = new ProjectFixture(folder).parse();
        ImpactReport report = analyze(ChangeTarget.ofType("shop.Price"));
        assertEquals(Set.of("shop.Cart", "shop.Shop", "shop.Mall"), report.impactedNames());
        assertEquals(List.of("shop.Price", "shop.Shop", "shop.Mall"), report.impacted().get(2).path());
        assertEquals("Class chain", report.strategy());
        assertEquals("class", new ClassChainStrategy().id());
    }

    @Test
    void findsNothingForUnusedType() {
        assertTrue(analyze(ChangeTarget.ofMember(new MemberId("shop.Label", "text()"))).impacted().isEmpty());
    }
}
