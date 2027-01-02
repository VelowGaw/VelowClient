package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadoutsTest {
    @Test void hiddenStatisticsDoNotInvalidateTheCurrentOnlySnapshot() {
        var r=new Readouts();var first=r.fps(144,120,30,null,null);
        assertArrayEquals(new String[]{"144 FPS"},first);assertEquals(144,r.current());
        assertSame(first,r.fps(144,90,12,null,null));
        var next=r.fps(145,90,12,null,null);assertNotSame(first,next);assertEquals(145,r.current());
        assertSame(next,r.fps(145,0,0,null,null));
    }
    @Test void visibleValuesLabelsAndTogglesInvalidateOnlyTheRequiredSnapshot() {
        var r=new Readouts();var both=r.fps(144,120,30,"Average (30 samples)","Minimum (30 samples)");
        assertArrayEquals(new String[]{"144 FPS","Average (30 samples)  120 FPS","Minimum (30 samples)  30 FPS"},both);
        assertSame(both,r.fps(144,120,30,"Average (30 samples)","Minimum (30 samples)"));
        var translated=r.fps(144,120,30,"Rata-rata (30 sampel)","Minimum (30 sampel)");
        assertNotSame(both,translated);assertEquals("Rata-rata (30 sampel)  120 FPS",translated[1]);
        var minimum=r.fps(144,0,30,null,"Minimum (30 samples)");
        assertEquals(2,minimum.length);assertSame(minimum,r.fps(144,999,30,null,"Minimum (30 samples)"));
        assertNotSame(minimum,r.fps(144,999,29,null,"Minimum (30 samples)"));
        var current=r.fps(144,120,30,null,null);assertEquals(1,current.length);
        assertEquals(2,r.fps(144,120,30,"Average (30 samples)",null).length);
    }
    @Test void historyHasAnExplicitUnavailableStateBeforeGameplaySamples() {
        var r=new Readouts();
        assertArrayEquals(new String[]{"0 FPS","Average  --","Minimum  --"},r.fps(0,0,0,"Average","Minimum"));
        var first=r.fps(60,60,60,"Average","Minimum");
        assertArrayEquals(new String[]{"60 FPS","Average  60 FPS","Minimum  60 FPS"},first);
        assertNotSame(first,r.fps(60,60,30,"Average","Minimum"));
    }
}
