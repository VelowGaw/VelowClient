package io.github.velowgaw.velow.modules;

/** Fixed ring: rendering never allocates a list and holding a button does not inflate CPS. */
public final class ClickWindow {
    private final long[] events = new long[128];
    private int cursor, size;
    public void click(long now) { events[cursor] = now; cursor = (cursor+1)%events.length; size = Math.min(events.length,size+1); }
    public int count(long now) {
        int count = 0;
        for (int i=0;i<size;i++) { long age = now-events[(cursor-1-i+events.length)%events.length]; if (age < 0 || age >= 1_000_000_000L) break; count++; }
        return count;
    }
    public void clear() { size = cursor = 0; }
}
