package io.github.velowgaw.velow.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MotionTest {
    @Test void reverseWithoutJumpAndReturnOnlyWhenFinished() {
        var motion = new Motion(0);
        assertEquals(0, motion.visibility(0));
        long t = 64_000_000;
        double visible = motion.visibility(t);
        assertTrue(visible > 0 && visible < 1);
        motion.toggle(t);
        assertEquals(visible, motion.visibility(t));
        t += 64_000_000;
        assertFalse(motion.finished(t));
        double partial = motion.visibility(t);
        motion.toggle(t);
        assertEquals(partial, motion.visibility(t));
        t += 240_000_000;
        assertEquals(1, motion.visibility(t));
        motion.toggle(t);
        assertTrue(motion.finished(t + 135_000_000));
        assertEquals(0, motion.visibility(t + 135_000_000));
    }

    @Test void rapidlyChangingPagesStartsFromCurrentSelection() {
        var motion = new Motion(0);
        motion.select(6, 0);
        assertTrue(motion.slide(0) > 0);
        double pos = motion.selection(60_000_000);
        motion.select(1, 60_000_000);
        assertEquals(pos, motion.selection(60_000_000));
        assertTrue(motion.slide(60_000_000) < 0);
        assertEquals(1, motion.selection(240_000_000));
        assertEquals(0, motion.slide(240_000_000));
    }
    @Test void coldInitializationCannotConsumeTheFirstVisibleTransition() {
        var motion = new Motion(0);
        long firstVisible = 2_000_000_000L;
        motion.open(firstVisible);
        assertEquals(0,motion.visibility(firstVisible));
        assertTrue(motion.visibility(firstVisible + 80_000_000L) > 0);
        assertTrue(motion.visibility(firstVisible + 80_000_000L) < 1);
        assertEquals(1,motion.visibility(firstVisible + 220_000_000L));
    }
}
