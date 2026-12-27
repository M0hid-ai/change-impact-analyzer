package impact.evaluation;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ScoreTest {

    @Test
    void comparesPredictionWithReality() {
        Score score = Score.of(Set.of("A", "B", "C"), Set.of("B", "C", "D", "E"));
        assertEquals(new Score(2, 1, 2), score);
        assertEquals(2 / 3.0, score.precision(), 1e-9);
        assertEquals(0.5, score.recall(), 1e-9);
        assertEquals(4 / 7.0, score.f1(), 1e-9);
        assertFalse(score.exact());
    }

    @Test
    void handlesEmptySets() {
        Score nothing = Score.of(Set.of(), Set.of());
        assertTrue(nothing.exact());
        assertEquals(1, nothing.f1());
        assertEquals(0, Score.of(Set.of(), Set.of("A")).f1());
    }

    @Test
    void addsUp() {
        assertEquals(new Score(3, 3, 3), Score.sum(List.of(new Score(1, 2, 3), new Score(2, 1, 0))));
    }
}
