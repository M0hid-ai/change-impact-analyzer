package impact.evaluation;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Compares predicted with actual impact. */
record Score(int truePositives, int falsePositives, int falseNegatives) {

    static Score of(Set<String> predicted, Set<String> actual) {
        Set<String> correct = new HashSet<>(predicted);
        correct.retainAll(actual);
        return new Score(correct.size(), predicted.size() - correct.size(), actual.size() - correct.size());
    }

    static Score sum(Collection<Score> scores) {
        return scores.stream().reduce(new Score(0, 0, 0), (a, b) -> new Score(
                a.truePositives + b.truePositives,
                a.falsePositives + b.falsePositives,
                a.falseNegatives + b.falseNegatives));
    }

    /** Share of warnings that were right. One when nothing was predicted, because no warning was wrong. */
    double precision() {
        int predicted = truePositives + falsePositives;
        return predicted == 0 ? 1 : (double) truePositives / predicted;
    }

    /** Share of real impact that was found. One when there was nothing to find. */
    double recall() {
        int actual = truePositives + falseNegatives;
        return actual == 0 ? 1 : (double) truePositives / actual;
    }

    double f1() {
        double sum = precision() + recall();
        return sum == 0 ? 0 : 2 * precision() * recall() / sum;
    }

    boolean exact() {
        return falsePositives == 0 && falseNegatives == 0;
    }
}
