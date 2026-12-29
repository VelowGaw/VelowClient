package io.github.velowgaw.velow.ui;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class BoundedCacheTest {
    @Test void stableLabelsAreCreatedOnlyOnceAndClearInvalidatesThem() {
        var calls = new AtomicInteger();
        var cache = new BoundedCache<String,Object>(3,key -> { calls.incrementAndGet(); return new Object(); });
        Object first = cache.get("same label");
        for (int i = 0; i < 10_000; i++) assertSame(first,cache.get("same label"));
        assertEquals(1,calls.get());
        cache.clear(); assertNotSame(first,cache.get("same label")); assertEquals(2,calls.get());
    }
    @Test void movingFpsAndSearchValuesHaveAHardMemoryBound() {
        var cache = new BoundedCache<String,String>(64,String::toUpperCase);
        for (int i = 0; i < 10_000; i++) {
            cache.get("fps " + i); assertTrue(cache.size() <= 64);
        }
        assertEquals(64,cache.size());
        assertEquals("FPS 9999",cache.get("fps 9999"));
    }
    @Test void recentlyUsedLabelsSurviveEviction() {
        var calls = new AtomicInteger();
        var cache = new BoundedCache<String,Integer>(2,k -> calls.incrementAndGet());
        int a = cache.get("a"); cache.get("b"); assertEquals(a,cache.get("a"));
        cache.get("c"); assertEquals(a,cache.get("a"));
        assertEquals(4,cache.get("b"));
        assertThrows(IllegalArgumentException.class,() -> new BoundedCache<>(0,String::valueOf));
    }
}
