package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisualTimeTest {
    @Test void noonPreservesDayAndIsIdempotent() {
        for(long time:new long[]{-48001,-24000,-1,0,1,6000,12000,23999,24000,48000,Long.MAX_VALUE}) {
            long noon=VisualTime.noon(time);
            assertEquals(Math.floorDiv(time,24000),Math.floorDiv(noon,24000));
            assertEquals(6000,Math.floorMod(noon,24000));
            assertEquals(noon,VisualTime.noon(noon));
        }
    }
    @Test void minimumClockCannotOverflowToTheFuture() {
        assertEquals(Long.MIN_VALUE,VisualTime.noon(Long.MIN_VALUE));
    }
}
