package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;
import static io.github.velowgaw.velow.Settings.Option.*;
import static org.junit.jupiter.api.Assertions.*;

class AmbientDensityTest {
    @Test void sameTypeCellAndMotionShareOnlyWithinOneTick() {
        var density = new AmbientDensity(256);
        assertFalse(density.duplicate("smoke", 6, 0, 0, 0, 0, 0, 0));
        assertTrue(density.duplicate("smoke", 6.1, 0.1, 0.1, 0, 0, 0, 0));
        assertFalse(density.duplicate("portal", 6, 0, 0, 0, 0, 0, 0));
        assertFalse(density.duplicate("smoke", 6.5, 0, 0, 0, 0, 0, 0));
        assertFalse(density.duplicate("smoke", 6, 0, 0, 0.25, 0, 0, 0));
        density.begin();
        assertFalse(density.duplicate("smoke", 6, 0, 0, 0, 0, 0, 0));
    }

    @Test void negativeCellsAndOppositeTrajectoriesStayDistinct() {
        var density = new AmbientDensity(256);
        assertFalse(density.duplicate("smoke", -0.1, 0, 0, 0.001, 0, 0, 0));
        assertTrue(density.duplicate("smoke", -0.2, 0, 0, 0.002, 0, 0, 0));
        assertFalse(density.duplicate("smoke", 0.1, 0, 0, 0.001, 0, 0, 0));
        assertFalse(density.duplicate("smoke", -0.1, 0, 0, -0.001, 0, 0, 0));
    }

    @Test void lighterDetailUsesOneBlockCellsInsteadOfHalfBlocks() {
        for(int tier=0;tier<3;tier++) {
            var density = new AmbientDensity(256);
            assertFalse(density.duplicate("smoke", 6.1, 0, 0, 0, 0, 0, tier));
            assertEquals(tier>0, density.duplicate("smoke", 6.6, 0, 0, 0, 0, 0, tier));
        }
    }

    @Test void invalidOrUnrepresentableInputsNeverMerge() {
        var density = new AmbientDensity(256);
        for(double value:new double[]{Double.NaN,Double.NEGATIVE_INFINITY,Double.POSITIVE_INFINITY,Double.MAX_VALUE}) {
            for(int i=0;i<2;i++) {
                assertFalse(density.duplicate("smoke", value, 0, 0, 0, 0, 0, 0));
                assertFalse(density.duplicate("smoke", 6, 0, 0, value, 0, 0, 0));
            }
        }
        assertFalse(density.duplicate(null, 6, 0, 0, 0, 0, 0, 0));
        assertFalse(density.duplicate("smoke", 6, 0, 0, 16, 0, 0, 0));
        assertFalse(density.duplicate("smoke", 6, 0, 0, 16, 0, 0, 0));
    }

    private static boolean particle(RenderBudget budget, double distance, double x) {
        return budget.skipAmbient("smoke", distance, 1, x, 0, 0, 0, 0, 0);
    }

    @Test void disabledParticlesAndBehindOnlyNeverReduceDensity() {
        var settings = new Settings();
        var budget = new RenderBudget(settings);
        for(int i=0;i<200;i++) assertFalse(particle(budget, 36, 6));
        settings.step(BEHIND,1);
        for(int i=0;i<200;i++) assertFalse(particle(budget, 36, 6));
    }

    @Test void closeEffectsRemainExemptFromDensityAndQuota() {
        var settings = new Settings(); settings.step(PARTICLES,1);
        var budget = new RenderBudget(settings);
        for(int i=0;i<200;i++) assertFalse(particle(budget, 16, 4));
        assertFalse(particle(budget, 36, 6));
        assertTrue(particle(budget, 36, 6));
    }

    @Test void duplicatesDoNotSpendAnotherCellsQuota() {
        var settings = new Settings(); settings.step(PARTICLES,1);
        var budget = new RenderBudget(settings);
        assertFalse(particle(budget, 36, 6));
        for(int i=0;i<200;i++) assertTrue(particle(budget, 36, 6));
        for(int i=1;i<96;i++) assertFalse(particle(budget, 36, 6+i));
        assertTrue(particle(budget, 36, 200));
        budget.sample(60,260);
        assertEquals(201,budget.lastSkipped());
    }

    @Test void tickResetWorldResetAndPauseDropPreviousDensity() {
        var settings = new Settings(); settings.step(PARTICLES,1);
        var budget = new RenderBudget(settings);
        assertFalse(particle(budget,36,6)); assertTrue(particle(budget,36,6));
        budget.beginTick(); assertFalse(particle(budget,36,6));
        budget.interrupt(); assertFalse(particle(budget,36,6));
        budget.reset(); assertFalse(particle(budget,36,6));
    }
}
