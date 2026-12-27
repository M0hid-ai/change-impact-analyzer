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

class MethodChainStrategyTest {

    @TempDir
    Path folder;

    private ProjectModel project;

    @BeforeEach
    void parse() {
        project = ProjectFixture.shop(folder).parse();
    }

    private ImpactReport analyze(ChangeTarget change) {
        return new MethodChainStrategy().analyze(project, change);
    }

    @Test
    void reportsOnlyUsersOfTheMember() {
        ImpactReport report = analyze(ChangeTarget.ofMember(new MemberId("shop.Price", "currency()")));
        assertEquals(Set.of("shop.Cart"), report.impactedNames());
        assertEquals("Method chain", report.strategy());
        assertEquals("method", new MethodChainStrategy().id());
    }

    @Test
    void explainsThePath() {
        ImpactReport report = analyze(ChangeTarget.ofMember(new MemberId("shop.Price", "cents()")));
        assertEquals(List.of("shop.Price#cents()", "shop.Cart#add(Price)", "shop.Shop#buy(int)"),
                report.impacted().get(1).path());
    }

    @Test
    void treatsTypeChangeAsChangeToEveryMember() {
        assertEquals(Set.of("shop.Cart", "shop.Shop"), analyze(ChangeTarget.ofType("shop.Price")).impactedNames());
    }

    @Test
    void rejectsUnknownNames() {
        assertThrows(IllegalArgumentException.class, () -> analyze(ChangeTarget.ofType("shop.Nothing")));
        assertThrows(IllegalArgumentException.class,
                () -> analyze(ChangeTarget.ofMember(new MemberId("shop.Price", "nothing()"))));
    }
}
