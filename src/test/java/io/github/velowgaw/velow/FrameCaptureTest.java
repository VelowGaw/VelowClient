package io.github.velowgaw.velow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static io.github.velowgaw.velow.FrameCapture.State.*;
import static io.github.velowgaw.velow.modules.Modules.Feature.FPS;
import static org.junit.jupiter.api.Assertions.*;

class FrameCaptureTest {
    @TempDir Path dir;
    private final Settings settings=new Settings();
    private final RenderBudget budget=new RenderBudget(settings);
    private final FrameCapture capture=budget.capture();

    private void start(){
        settings.apply(Settings.Profile.BOOST);
        capture.start(settings,"1.21.11",720,480,260,false,false,List.of(FPS));
    }

    @Test void optInSampleKeepsStallsAndExcludesMenuTime() throws IOException {
        budget.frame(123);budget.frame(456);budget.interrupt();assertEquals(IDLE,capture.state());
        start();assertThrows(IllegalStateException.class,this::start);
        budget.frame(0);budget.frame(10_000_000L);budget.interrupt();
        budget.frame(90_000_000_000L);budget.frame(90_020_000_000L);
        assertEquals(RECORDING,capture.state());assertEquals(0,capture.seconds());
        assertThrows(IllegalStateException.class,()->capture.save(dir));
        budget.frame(149_990_000_000L);budget.frame(151_000_000_000L);
        assertEquals(COMPLETE,capture.state());assertEquals(60,capture.seconds());
        budget.reset();String result=Files.readString(capture.save(dir));
        assertTrue(result.contains("\"frames\":3,\"elapsed_ns\":60000000000,\"median_fps\":50.000,\"p50_ms\":20.000"));
        assertTrue(result.endsWith("\"raw_ns\":[10000000,20000000,59970000000]}\n"));
        assertTrue(result.contains("\"TARGET\":240"));assertTrue(result.contains("\"hud\":[\"FPS\"]"));
        assertFalse(result.contains("BADGES"));assertEquals(IDLE,capture.state());
    }
    @Test void failedSaveCanBeRetriedWithAllIntervalsAndPercentiles() throws IOException {
        start();for(int i=1;i<=100;i++)capture.frame(i*12_000_000L);
        Path file=Files.createFile(dir.resolve("file"));
        assertThrows(IOException.class,()->capture.save(file));assertEquals(COMPLETE,capture.state());
        var json=Files.readString(capture.save(dir.resolve("velow-frames")));
        assertTrue(json.contains("\"p50_ms\":606.000,\"p95_ms\":1140.000,\"p99_ms\":1188.000"));
        assertTrue(json.contains("\"frames\":100"));assertEquals(IDLE,capture.state());
    }
    @Test void changedWorldOrConditionsCannotBeExportedAsMatchedData(){
        start();capture.check(720,480,260,false,false,List.of(FPS));assertEquals(RECORDING,capture.state());
        budget.reset();assertEquals(CHANGED,capture.state());capture.discard();
        for(int i=0;i<6;i++){
            start();capture.check(i==0?640:720,i==1?500:480,i==2?120:260,i==3,i==4,i==5?List.of():List.of(FPS));
            assertEquals(CHANGED,capture.state());assertThrows(IllegalStateException.class,()->capture.save(dir));
            capture.discard();assertEquals(IDLE,capture.state());
        }
    }
    @Test void fixedCapacityDoesNotOverwriteOrExportAnIncompleteSample(){
        start();for(int i=0;i<70000;i++)capture.frame(500_000L);
        assertEquals(FULL,capture.state());assertEquals(32,capture.seconds());
        assertThrows(IllegalStateException.class,()->capture.save(dir));capture.discard();
        assertThrows(IllegalArgumentException.class,()->capture.start(settings,"1.2\"",1,1,60,false,false,List.of()));
        assertEquals(IDLE,capture.state());
    }
}
