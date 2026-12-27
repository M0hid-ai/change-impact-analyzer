package impact.evaluation;

import impact.analysis.ImpactStrategy;
import impact.analysis.Strategies;
import impact.model.ChangeTarget;
import impact.model.ImpactedType;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.TypeInfo;
import impact.parser.MethodSites;
import impact.parser.ProjectParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Compares the impact strategies with what really happens.
 *
 * <p>Every method of the subject is changed automatically in two ways. A <em>rename</em> shows which
 * files stop compiling. A <em>stub</em>, where the body only returns a default value, shows which
 * classes have failing unit tests. The affected classes are the ground truth.
 *
 * <p>Usage: {@code Experiment <accuracy|risk|speed> <name> <main sources> <test sources> <output folder>}.
 * Risk reuses the ground truth saved by accuracy. Speed is a separate run because it must not
 * share the processor with other work.
 */
public final class Experiment {

    private static final int THREADS = Math.max(1, Runtime.getRuntime().availableProcessors() - 2);
    private static final int TIMING_ROUNDS = 30;

    /** Real impact of one change. {@code detected} is false when no test noticed a stub. */
    private record Observation(String change, String kind, ChangeTarget target, Set<String> actual, boolean detected) {
    }

    private final String subject;
    private final Path output;
    private final List<Path> classpath;
    private final Map<Path, String> mainSources;
    private final Map<Path, String> testSources;
    private final Map<Path, String> typeByFile;
    private final ProjectModel project;
    private final Path mainRoot;

    private Experiment(String subject, Path mainRoot, Path testRoot, Path output) throws Exception {
        this.subject = subject;
        this.mainRoot = mainRoot;
        this.output = output;
        this.classpath = Arrays.stream(System.getProperty("java.class.path").split(java.io.File.pathSeparator))
                .map(Path::of).filter(path -> path.toString().endsWith(".jar")).toList();
        this.mainSources = read(mainRoot);
        this.testSources = read(testRoot);
        this.project = new ProjectParser().parse(mainRoot);
        this.typeByFile = project.types().stream().collect(Collectors.toMap(TypeInfo::file, TypeInfo::name));
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[4]);
        Files.createDirectories(output);
        Experiment experiment = new Experiment(args[1], Path.of(args[2]).toAbsolutePath().normalize(),
                Path.of(args[3]).toAbsolutePath().normalize(), output);
        switch (args[0]) {
            case "accuracy" -> experiment.measureAccuracy();
            case "risk" -> experiment.checkRiskLevels();
            case "speed" -> experiment.measureSpeed();
            default -> throw new IllegalArgumentException("Choose accuracy, risk or speed, not " + args[0]);
        }
        System.exit(0); // a stubbed loop may have left a test thread running
    }

    private static Map<Path, String> read(Path root) throws IOException {
        Map<Path, String> sources = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java"))
                    .filter(Experiment::belongsToSubject).sorted().toList()) {
                sources.put(file, Files.readString(file));
            }
        }
        return sources;
    }

    /** Leaves out this harness, and the window test because it needs a screen. */
    private static boolean belongsToSubject(Path file) {
        return !file.toString().contains("evaluation") && !file.endsWith("MainWindowTest.java");
    }

    private void measureAccuracy() throws Exception {
        List<MethodSites.Site> sites = MethodSites.find(List.copyOf(mainSources.keySet()));
        List<Observation> observations = observe(sites);
        writeChanges(observations);
        writeSummary(observations, sites.size());
    }

    private List<Observation> observe(List<MethodSites.Site> sites) throws Exception {
        Map<Path, String> everything = new LinkedHashMap<>(mainSources);
        everything.putAll(testSources);
        InMemoryCompiler.Result original = InMemoryCompiler.compile(everything, classpath);
        if (!original.filesWithErrors().isEmpty()) {
            throw new IllegalStateException("Subject does not compile: " + original.filesWithErrors());
        }
        Path originalClasses = Files.createTempDirectory("subject-classes");
        for (Map.Entry<String, byte[]> entry : original.classes().entrySet()) {
            Path file = originalClasses.resolve(entry.getKey().replace('.', '/') + ".class");
            Files.createDirectories(file.getParent());
            Files.write(file, entry.getValue());
        }
        List<String> testClasses = original.classes().keySet().stream()
                .filter(name -> name.endsWith("Test")).sorted().toList();
        Set<String> alreadyFailing =
                TestSuiteRunner.failingTestClasses(original.classes(), Map.of(), testClasses);
        if (!alreadyFailing.isEmpty()) {
            throw new IllegalStateException("Tests fail before any change: " + alreadyFailing);
        }

        List<Path> withOriginal = new ArrayList<>(classpath);
        withOriginal.add(originalClasses);
        List<Callable<Observation>> jobs = new ArrayList<>();
        for (MethodSites.Site site : sites) {
            jobs.add(() -> rename(site));
            if (!site.alreadyStub(mainSources.get(site.file()))) {
                jobs.add(() -> stub(site, original.classes(), withOriginal, testClasses));
            }
        }
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        try {
            List<Observation> observations = new ArrayList<>();
            for (Future<Observation> result : pool.invokeAll(jobs)) {
                observations.add(result.get());
            }
            return observations;
        } finally {
            pool.shutdownNow();
        }
    }

    private Observation rename(MethodSites.Site site) throws IOException {
        Map<Path, String> changed = new LinkedHashMap<>(mainSources);
        changed.computeIfPresent(site.file(), (file, source) -> site.withNewName(source));
        Set<String> broken = InMemoryCompiler.compile(changed, classpath).filesWithErrors().stream()
                .map(typeByFile::get).collect(Collectors.toCollection(TreeSet::new));
        broken.remove(site.id().type());
        return new Observation(site.id().toString(), "rename", ChangeTarget.ofMember(site.id()), broken, true);
    }

    private Observation stub(MethodSites.Site site, Map<String, byte[]> original, List<Path> withOriginal,
                             List<String> testClasses) throws Exception {
        String source = site.withStubbedBody(mainSources.get(site.file()));
        InMemoryCompiler.Result changed = InMemoryCompiler.compile(Map.of(site.file(), source), withOriginal);
        if (!changed.filesWithErrors().isEmpty()) {
            throw new IllegalStateException("Stub does not compile: " + site.id());
        }
        Set<String> affected = TestSuiteRunner.failingTestClasses(original, changed.classes(), testClasses).stream()
                .map(name -> name.substring(0, name.length() - "Test".length()))
                .collect(Collectors.toCollection(TreeSet::new));
        boolean detected = !affected.isEmpty();
        affected.remove(site.id().type());
        return new Observation(site.id().toString(), "stub", ChangeTarget.ofMember(site.id()), affected, detected);
    }

    /** Classes whose impact can be observed: all of them for renames, tested ones for stubs. */
    private Set<String> observable(String kind) {
        Set<String> tested = testSources.keySet().stream()
                .map(file -> file.getFileName().toString().replace("Test.java", "")).collect(Collectors.toSet());
        return project.types().stream()
                .filter(type -> kind.equals("rename") || tested.contains(type.simpleName()))
                .map(TypeInfo::name).collect(Collectors.toSet());
    }

    private Score score(ImpactStrategy strategy, Observation observation) {
        Set<String> predicted = new TreeSet<>(strategy.analyze(project, observation.target()).impactedNames());
        predicted.retainAll(observable(observation.kind()));
        Set<String> actual = new TreeSet<>(observation.actual());
        actual.retainAll(observable(observation.kind()));
        return Score.of(predicted, actual);
    }

    private void writeChanges(List<Observation> observations) throws IOException {
        StringBuilder csv = new StringBuilder("subject,kind,change,detected,strategy,tp,fp,fn,actual\n");
        for (Observation observation : observations) {
            for (ImpactStrategy strategy : Strategies.all()) {
                Score score = score(strategy, observation);
                csv.append(String.format(Locale.ROOT, "%s,%s,\"%s\",%s,%s,%d,%d,%d,%s%n", subject, observation.kind(),
                        observation.change(), observation.detected(), strategy.id(), score.truePositives(),
                        score.falsePositives(), score.falseNegatives(), String.join(" ", observation.actual())));
            }
        }
        Files.writeString(output.resolve(subject + "-changes.csv"), csv.toString().replace("\r\n", "\n"));
    }

    private void writeSummary(List<Observation> observations, int methods) throws IOException {
        StringBuilder csv = new StringBuilder(
                "subject,kind,changes,undetected,strategy,tp,fp,fn,precision,recall,f1,exact\n");
        for (String kind : List.of("rename", "stub")) {
            List<Observation> ofKind = observations.stream().filter(o -> o.kind().equals(kind)).toList();
            List<Observation> usable = ofKind.stream().filter(Observation::detected).toList();
            for (ImpactStrategy strategy : Strategies.all()) {
                List<Score> scores = usable.stream().map(observation -> score(strategy, observation)).toList();
                Score total = Score.sum(scores);
                csv.append(String.format(Locale.ROOT, "%s,%s,%d,%d,%s,%d,%d,%d,%.3f,%.3f,%.3f,%d%n", subject, kind,
                        usable.size(), ofKind.size() - usable.size(), strategy.id(), total.truePositives(),
                        total.falsePositives(), total.falseNegatives(), total.precision(), total.recall(), total.f1(),
                        scores.stream().filter(Score::exact).count()));
            }
        }
        Files.writeString(output.resolve(subject + "-summary.csv"), csv.toString().replace("\r\n", "\n"));
        int lines = project.types().stream().mapToInt(TypeInfo::lines).sum();
        System.out.printf(Locale.ROOT, "%s: %d types, %d lines, %d methods, %d type links, %d member links%n",
                subject, project.types().size(), lines, methods, project.typeGraph().edgeCount(),
                project.memberGraph().edgeCount());
        System.out.print(csv);
    }

    /** Counts how many method chain predictions came true at each risk level. */
    private void checkRiskLevels() throws Exception {
        Pattern row = Pattern.compile("[^,]+,([^,]+),\"([^\"]+)\",true,method,\\d+,\\d+,\\d+,(.*)");
        ImpactStrategy strategy = Strategies.byId("method");
        Map<String, int[]> counts = new TreeMap<>();
        for (String line : Files.readAllLines(output.resolve(subject + "-changes.csv"))) {
            Matcher matcher = row.matcher(line);
            if (!matcher.matches()) {
                continue;
            }
            String kind = matcher.group(1);
            String[] change = matcher.group(2).split("#", 2);
            Set<String> actual = Set.of(matcher.group(3).split(" "));
            ChangeTarget target = ChangeTarget.ofMember(new MemberId(change[0], change[1]));
            for (ImpactedType type : strategy.analyze(project, target).impacted()) {
                if (observable(kind).contains(type.name())) {
                    int[] count = counts.computeIfAbsent(kind + "," + type.risk().ordinal() + type.risk(), k -> new int[2]);
                    count[0]++;
                    count[1] += actual.contains(type.name()) ? 1 : 0;
                }
            }
        }
        StringBuilder csv = new StringBuilder("subject,kind,risk,predicted,correct,share\n");
        counts.forEach((key, count) -> csv.append(String.format(Locale.ROOT, "%s,%s,%d,%d,%.3f\n", subject,
                key.replaceFirst(",\\d", ","), count[0], count[1], (double) count[1] / count[0])));
        Files.writeString(output.resolve(subject + "-risk.csv"), csv);
        System.out.print(csv);
    }

    /** One thread, one change at a time. The first half of the rounds only warms up the JVM. */
    private void measureSpeed() throws Exception {
        List<ChangeTarget> targets = MethodSites.find(List.copyOf(mainSources.keySet())).stream()
                .map(site -> ChangeTarget.ofMember(site.id())).toList();
        StringBuilder csv = new StringBuilder("subject,step,median_ms\n");
        List<Double> parse = new ArrayList<>();
        for (int round = 0; round < TIMING_ROUNDS; round++) {
            long start = System.nanoTime();
            new ProjectParser().parse(mainRoot);
            parse.add((System.nanoTime() - start) / 1e6);
        }
        csv.append(String.format(Locale.ROOT, "%s,parse,%.3f%n", subject, median(parse)));
        for (ImpactStrategy strategy : Strategies.all()) {
            List<Double> perChange = new ArrayList<>();
            for (int round = 0; round < TIMING_ROUNDS * 10; round++) {
                long start = System.nanoTime();
                for (ChangeTarget target : targets) {
                    strategy.analyze(project, target);
                }
                perChange.add((System.nanoTime() - start) / 1e6 / targets.size());
            }
            csv.append(String.format(Locale.ROOT, "%s,%s,%.4f%n", subject, strategy.id(), median(perChange)));
        }
        Files.writeString(output.resolve(subject + "-timing.csv"), csv.toString().replace("\r\n", "\n"));
        System.out.print(csv);
    }

    /** Median of the second half of the rounds, after warm-up. */
    private static double median(List<Double> values) {
        List<Double> settled = values.subList(values.size() / 2, values.size()).stream().sorted().toList();
        return settled.get(settled.size() / 2);
    }
}
