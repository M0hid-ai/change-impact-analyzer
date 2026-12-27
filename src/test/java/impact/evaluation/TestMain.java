package impact.evaluation;

import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/** Runs every JUnit test in a folder of compiled classes and prints each result. */
public final class TestMain {

    private TestMain() {
    }

    public static void main(String[] args) {
        AtomicInteger passed = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();
        AtomicInteger skipped = new AtomicInteger();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectClasspathRoots(Set.of(Path.of(args[0])))).build();
        LauncherFactory.create().execute(request, new TestExecutionListener() {
            private TestPlan plan;

            @Override
            public void testPlanExecutionStarted(TestPlan started) {
                plan = started;
            }

            @Override
            public void executionFinished(TestIdentifier test, TestExecutionResult result) {
                boolean ok = result.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                boolean skippedTest = result.getStatus() == TestExecutionResult.Status.ABORTED;
                if (!test.isTest() && ok) {
                    return;
                }
                (ok ? passed : skippedTest ? skipped : failed).incrementAndGet();
                String parent = plan.getParent(test).map(TestIdentifier::getDisplayName).orElse("");
                System.out.println((ok ? "PASS  " : skippedTest ? "SKIP  " : "FAIL  ") + parent + "." + test.getDisplayName());
                result.getThrowable().ifPresent(error -> System.out.println("      " + error));
            }
        });
        System.out.println(passed + " passed, " + failed + " failed, " + skipped + " skipped");
        System.exit(failed.get() == 0 && passed.get() > 0 ? 0 : 1);
    }
}
