package io.github.velowgaw.velow;

import java.util.Queue;
import java.util.function.LongSupplier;

/** Only the ordinary terrain update pass is paced. Keep the original FIFO and its futures intact. */
public final class ChunkWork {
    private ChunkWork() { }

    public static boolean pump(Queue<Runnable> uploads, int tier, LongSupplier clock) {
        if (uploads.isEmpty()) return false;
        long start = clock.getAsLong();
        long nanos = 1_000_000L - 200_000L * tier;
        int remaining = 5 - tier;
        do {
            Runnable next = uploads.poll();
            if (next == null) return false;
            next.run();
        } while (--remaining > 0 && clock.getAsLong() - start < nanos);
        return !uploads.isEmpty();
    }
}
