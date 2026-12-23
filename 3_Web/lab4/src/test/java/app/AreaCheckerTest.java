package app;

import app.service.AreaChecker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AreaCheckerTest {

    private final AreaChecker checker = new AreaChecker();

    @Test
    void hits() {
        assertTrue(checker.contains(0.5, 0.5, 2));
        assertTrue(checker.contains(1, -1, 2));
        assertTrue(checker.contains(0, -2, 2));
        assertTrue(checker.contains(0, 1, 2));
        assertTrue(checker.contains(0, 0, 2));
        assertTrue(checker.contains(0.6, -0.8, 2));
        assertTrue(checker.contains(-0.5, 0.5, 2));
        assertTrue(checker.contains(-0.5, 0.2, 2));
        assertTrue(checker.contains(-2, 0.4, 5));
        assertTrue(checker.contains(0, -1, 5));
    }

    @Test
    void misses() {
        assertFalse(checker.contains(1, 0.5, 2));
        assertFalse(checker.contains(-1, -1, 2));
        assertFalse(checker.contains(1.1, -1, 2));
        assertFalse(checker.contains(0, -2.1, 2));
        assertFalse(checker.contains(-0.8, 0.3, 2));
        assertFalse(checker.contains(-2, 1, 5));
    }
}
