package impact.evaluation;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

/** Runs a subject's own JUnit tests against a given version of its classes. */
final class TestSuiteRunner {

    /** Loads the subject from memory before asking the parent, so every run gets fresh classes. */
    private static final class SubjectLoader extends ClassLoader {
        private final Map<String, byte[]> original;
        private final Map<String, byte[]> changed;

        SubjectLoader(Map<String, byte[]> original, Map<String, byte[]> changed) {
            super(TestSuiteRunner.class.getClassLoader());
            this.original = original;
            this.changed = changed;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            byte[] bytes = changed.getOrDefault(name, original.get(name));
            if (bytes == null) {
                return super.loadClass(name, resolve);
            }
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                return loaded != null ? loaded : defineClass(name, bytes, 0, bytes.length);
            }
        }
    }

    private TestSuiteRunner() {
    }

    /** Returns the names of the test classes in which at least one test fails. */
    static Set<String> failingTestClasses(Map<String, byte[]> original, Map<String, byte[]> changed,
                                          List<String> testClasses) throws ClassNotFoundException {
        SubjectLoader loader = new SubjectLoader(original, changed);
        LauncherDiscoveryRequestBuilder request = LauncherDiscoveryRequestBuilder.request()
                .configurationParameter("junit.jupiter.execution.timeout.default", "5s")
                .configurationParameter("junit.jupiter.execution.timeout.thread.mode.default", "SEPARATE_THREAD");
        for (String testClass : testClasses) {
            request.selectors(DiscoverySelectors.selectClass(loader.loadClass(testClass)));
        }
        Set<String> failing = new ConcurrentSkipListSet<>();
        TestExecutionListener listener = new TestExecutionListener() {
            @Override
            public void executionFinished(TestIdentifier test, TestExecutionResult result) {
                if (result.getStatus() == TestExecutionResult.Status.FAILED) {
                    test.getSource().ifPresent(source -> {
                        if (source instanceof MethodSource method) {
                            failing.add(method.getClassName());
                        } else if (source instanceof ClassSource type) {
                            failing.add(type.getClassName());
                        }
                    });
                }
            }
        };
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(loader);
        try {
            LauncherDiscoveryRequest built = request.build();
            LauncherFactory.create().execute(built, listener);
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
        }
        return failing;
    }
}
