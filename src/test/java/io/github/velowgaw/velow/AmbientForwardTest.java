package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;
import static io.github.velowgaw.velow.Settings.Option.*;
import static org.junit.jupiter.api.Assertions.*;

/** Direction preparation must not alter admission, density or Monitor counts. */
class AmbientForwardTest {
    @Test void directionIsRequestedOnlyWhereItCanChangeTheDecision() {
        var settings=new Settings();var budget=new RenderBudget(settings);
        for(double distance:new double[]{Double.NEGATIVE_INFINITY,-1,0,16,36,64,Math.nextUp(64d),Double.POSITIVE_INFINITY,Double.NaN})
            assertFalse(budget.needsAmbientForward(distance));
        settings.step(BEHIND,1);
        for(double distance:new double[]{Double.NEGATIVE_INFINITY,-1,0,16,36,64,Double.NaN})
            assertFalse(budget.needsAmbientForward(distance));
        for(double distance:new double[]{Math.nextUp(64d),100,Double.POSITIVE_INFINITY})
            assertTrue(budget.needsAmbientForward(distance));
        settings.step(BEHIND,1);assertFalse(budget.needsAmbientForward(100));
    }

    private static boolean lazy(RenderBudget budget,Object kind,double distance,double forward,double cell) {
        return budget.skipAmbient(kind,distance,budget.needsAmbientForward(distance)?forward:0,
                cell,0,0,0,0,0);
    }
    private static void same(RenderBudget eager,RenderBudget candidate,Object kind,double distance,double forward,double cell) {
        assertEquals(eager.skipAmbient(kind,distance,forward,cell,0,0,0,0,0),
                lazy(candidate,kind,distance,forward,cell));
    }

    @Test void lazyDirectionPreservesSwitchesBoundariesExceptionalValuesAndCounters() {
        for(boolean particles:new boolean[]{false,true})for(boolean behind:new boolean[]{false,true}) {
            var settings=new Settings();
            if(particles)settings.step(PARTICLES,1);if(behind)settings.step(BEHIND,1);
            var eager=new RenderBudget(settings);var lazy=new RenderBudget(settings);
            double cell=0;
            for(double distance:new double[]{Double.NEGATIVE_INFINITY,-1,0,16,Math.nextUp(16d),36,
                    Math.nextDown(64d),64,Math.nextUp(64d),100,10000,Double.POSITIVE_INFINITY,Double.NaN})
                for(double forward:new double[]{Double.NEGATIVE_INFINITY,-3,-2,Math.nextUp(-2d),0,3,Double.POSITIVE_INFINITY,Double.NaN})
                    same(eager,lazy,"smoke",distance,forward,cell++);
            eager.sample(60,260);lazy.sample(60,260);
            assertEquals(eager.lastSkipped(),lazy.lastSkipped());
        }
    }

    @Test void lazyDirectionPreservesDensityQuotaAndLifecycle() {
        for(boolean behind:new boolean[]{false,true}) {
            var settings=new Settings();settings.step(PARTICLES,1);if(behind)settings.step(BEHIND,1);
            var eager=new RenderBudget(settings);var lazy=new RenderBudget(settings);
            for(int cycle=0;cycle<3;cycle++) {
                // Close particles remain exempt; duplicates must release admission for another cell.
                for(int i=0;i<200;i++)same(eager,lazy,"smoke",16,-100,4);
                for(int i=0;i<200;i++)same(eager,lazy,"smoke",36,-100,6);
                for(int i=1;i<=100;i++)same(eager,lazy,"smoke",36,100,6+i);
                // A new type and the exact eight-block boundary keep their existing policy.
                same(eager,lazy,"portal",64,Double.NaN,7);
                same(eager,lazy,"portal",Math.nextUp(64d),-3,8);
                eager.sample(60,260);lazy.sample(60,260);
                assertEquals(eager.lastSkipped(),lazy.lastSkipped());
                if(cycle==0){eager.beginTick();lazy.beginTick();}
                else if(cycle==1){eager.interrupt();lazy.interrupt();}
                else {eager.reset();lazy.reset();}
            }
        }
    }
}
