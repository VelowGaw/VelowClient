package io.github.velowgaw.velow.ui;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.function.Function;

/** Render-thread memoization with a hard limit; dynamic FPS/search strings cannot grow it forever. */
public final class BoundedCache<K,V> {
    private final int limit;
    private final Function<K,V> create;
    private final LinkedHashMap<K,V> entries = new LinkedHashMap<>(32,.75f,true);

    public BoundedCache(int limit, Function<K,V> create) {
        if (limit < 1) throw new IllegalArgumentException("Positive cache limit required");
        this.limit = limit; this.create = Objects.requireNonNull(create);
    }
    public V get(K key) {
        V result = entries.get(key);
        if (result != null) return result;
        result = Objects.requireNonNull(create.apply(key));
        if (entries.size() == limit) entries.remove(entries.keySet().iterator().next());
        entries.put(key,result);
        return result;
    }
    public int size() { return entries.size(); }
    public void clear() { entries.clear(); }
}
