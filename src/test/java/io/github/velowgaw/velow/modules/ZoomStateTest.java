package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ZoomStateTest {
    private static double held(ZoomState z,boolean held,boolean smooth,long now) {
        return z.sample(true,held,true,smooth,3,now);
    }
    @Test void holdModeUsesTheRequestedFactorAndRestoresImmediatelyWithoutSmoothing() {
        var z=new ZoomState();
        assertEquals(1,held(z,false,false,0));
        assertEquals(1.0/3,held(z,true,false,1));
        assertEquals(.25,z.sample(true,true,true,false,4,2));
        assertEquals(1,held(z,false,false,3));
    }
    @Test void toggleModeUsesPhysicalPressesEvenWhenTheKeyWasReleasedBeforeSampling() {
        var z=new ZoomState();z.press(false);
        assertEquals(1.0/3,z.sample(true,false,false,false,3,1));
        assertEquals(1.0/3,z.sample(true,true,false,false,3,2));
        assertEquals(1.0/3,z.sample(true,false,false,false,3,3));
        z.press(false);assertEquals(1,z.sample(true,false,false,false,3,4));
    }
    @Test void multipleFastPressesAreNotLostOrRepeatedPerFrame() {
        var z=new ZoomState();z.press(false);z.press(false);
        assertEquals(1,z.sample(true,false,false,false,3,1));
        z.press(false);
        for(int i=0;i<100;i++)assertEquals(1.0/3,z.sample(true,false,false,false,3,i+2));
    }
    @Test void smoothingIsMonotonicBoundedAndFinishes() {
        var z=new ZoomState();assertEquals(1,held(z,true,true,0));
        double previous=1;
        for(int i=1;i<=18;i++) {
            double next=held(z,true,true,i*10_000_000L);
            assertTrue(next<=previous && next>=1.0/3);previous=next;
        }
        assertEquals(1.0/3,previous);
    }
    @Test void transitionDoesNotDependOnFrameRateOrRepeatedQueriesAtOneTimestamp() {
        var fast=new ZoomState();var slow=new ZoomState();held(fast,true,true,0);held(slow,true,true,0);
        for(int i=1;i<90;i++)held(fast,true,true,i*1_000_000L);
        double expected=held(slow,true,true,90_000_000L);
        assertEquals(expected,held(fast,true,true,90_000_000L));
        assertEquals(expected,held(fast,true,true,90_000_000L));
    }
    @Test void reversingMidTransitionHasNoJumpAndReturnsToOne() {
        var z=new ZoomState();held(z,true,true,0);
        double before=held(z,true,true,90_000_000L);
        assertEquals(before,held(z,false,true,90_000_000L));
        assertEquals(1,held(z,false,true,270_000_000L));
    }
    @Test void changingFactorStartsFromTheCurrentValue() {
        var z=new ZoomState();held(z,true,true,0);held(z,true,true,180_000_000L);
        assertEquals(1.0/3,z.sample(true,true,true,true,6,200_000_000L));
        assertEquals(1.0/6,z.sample(true,true,true,true,6,380_000_000L));
    }
    @Test void disallowingZoomImmediatelyClearsToggleAndTransition() {
        var z=new ZoomState();z.press(false);z.sample(true,false,false,true,3,0);
        assertEquals(1,z.sample(false,false,false,true,3,90_000_000L));
        assertEquals(1,z.sample(true,false,false,true,3,100_000_000L));
    }
    @Test void modeChangeAndResetCannotLeaveAStuckToggle() {
        var z=new ZoomState();z.press(false);assertEquals(1.0/3,z.sample(true,false,false,false,3,0));
        assertEquals(1,held(z,false,false,1));
        z.press(true);assertEquals(1,z.sample(true,false,false,false,3,2));
        z.press(false);z.reset();assertEquals(1,z.sample(true,false,false,false,3,3));
    }
    @Test void invalidAndExtremeFactorsNeverProduceNonfiniteZoom() {
        var z=new ZoomState();
        assertEquals(1.0/3,z.sample(true,true,true,false,Double.NaN,0));
        assertEquals(1.0/3,z.sample(true,true,true,false,Double.POSITIVE_INFINITY,1));
        assertEquals(1.0/1.5,z.sample(true,true,true,false,-10,2));
        assertEquals(.1,z.sample(true,true,true,false,1000,3));
    }
    @Test void disablingSmoothingSnapsToTheRequestedStateWithoutRestartingIt() {
        var z=new ZoomState();held(z,true,true,0);held(z,true,true,90_000_000L);
        assertEquals(1.0/3,held(z,true,false,90_000_000L));
        assertEquals(1.0/3,held(z,true,true,100_000_000L));
        assertEquals(1,held(z,false,false,110_000_000L));
    }
    @Test void nanoTimeMayStartNegativeAndWrapWithoutChangingElapsedTime() {
        var negative=new ZoomState();held(negative,true,true,-200_000_000L);
        assertEquals(1.0/3,held(negative,true,true,-20_000_000L));
        var wrapped=new ZoomState();long start=Long.MAX_VALUE-90_000_000L;
        held(wrapped,true,true,start);
        assertEquals(1.0/3,held(wrapped,true,true,start+180_000_000L));
    }
}
