package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.LongSupplier;

/** Render-side connection cache. Transport must verify a peer before binding its observed entity.
 * A service handle, account name or UUID alone is never entity verification. No network I/O here. */
public final class CosmeticPlayers {
    private static final java.util.concurrent.atomic.AtomicReference<Connection> ACTIVE=new java.util.concurrent.atomic.AtomicReference<>();
    private CosmeticPlayers() {}
    public static Item selected(UUID target,UUID local,Slot slot,CosmeticSettings settings) {
        Objects.requireNonNull(slot);Objects.requireNonNull(settings);
        if(target==null || local==null)return null;
        if(target.equals(local))return settings.selected(slot);
        Connection connection=ACTIVE.get();
        Entry entry=connection==null?null:connection.entry(target,local);
        return entry==null?null:entry.items.get(slot);
    }
    public static boolean reducedMotion(UUID target,UUID local,CosmeticSettings settings) {
        Objects.requireNonNull(settings);
        if(settings.reducedMotion())return true;
        if(target==null || local==null || target.equals(local))return false;
        Connection connection=ACTIVE.get();
        Entry entry=connection==null?null:connection.entry(target,local);
        return entry!=null && entry.reduced;
    }
    public static synchronized Connection openConnection(UUID local,Function<UUID,Object> observedEntity) {
        return openConnection(local,observedEntity,System::nanoTime);
    }
    static synchronized Connection openConnection(UUID local,Function<UUID,Object> observedEntity,LongSupplier clock) {
        var connection=new Connection(local,observedEntity,clock);
        var previous=ACTIVE.getAndSet(connection);if(previous!=null)previous.close();return connection;
    }
    private record Entry(Object entity,Map<Slot,Item> items,boolean reduced,long revision,long expires) {}
    public static final class Connection implements AutoCloseable {
        private static final int LIMIT=512;
        private final UUID local;
        private final Function<UUID,Object> observed;
        private final LongSupplier clock;
        private volatile Map<UUID,Entry> entries=Map.of();
        private volatile boolean closed;
        private Connection(UUID local,Function<UUID,Object> observed,LongSupplier clock) {
            this.local=Objects.requireNonNull(local);this.observed=Objects.requireNonNull(observed);this.clock=Objects.requireNonNull(clock);
        }
        /** Called only after connection-local challenge verification by the transport.
         * All four slots are validated atomically; empty IDs clear a slot. Maximum lease is 30 seconds. */
        public synchronized boolean bindVerified(UUID target,Object entity,Map<Slot,String> choices,boolean reduced,long revision,int leaseSeconds) {
            if(closed || target==null || target.equals(local) || entity==null || observed.apply(target)!=entity
                    || choices==null || choices.size()!=Slot.values().length || revision<0 || leaseSeconds<1 || leaseSeconds>30)return false;
            var selected=new EnumMap<Slot,Item>(Slot.class);
            for(Slot slot:Slot.values()) {
                String id=choices.get(slot);if(id==null)return false;
                if(!id.isEmpty()) { Item item=CosmeticCatalog.find(slot,id);if(item==null)return false;selected.put(slot,item); }
            }
            Entry old=entries.get(target);
            if(old!=null && old.entity==entity && (revision<old.revision || revision==old.revision && (!old.items.equals(selected) || old.reduced!=reduced)))return false;
            long now=clock.getAsLong();
            var copy=new HashMap<UUID,Entry>();
            for(var pair:entries.entrySet())if(now-pair.getValue().expires<0 && observed.apply(pair.getKey())==pair.getValue().entity)copy.put(pair.getKey(),pair.getValue());
            if(!copy.containsKey(target) && copy.size()>=LIMIT)return false;
            copy.put(target,new Entry(entity,Map.copyOf(selected),reduced,revision,now+leaseSeconds*1_000_000_000L));
            entries=Map.copyOf(copy);return true;
        }
        private Entry entry(UUID target,UUID viewer) {
            if(closed || !local.equals(viewer))return null;
            Entry entry=entries.get(target);
            return entry!=null && clock.getAsLong()-entry.expires<0 && observed.apply(target)==entry.entity?entry:null;
        }
        public synchronized void forget(UUID target) {
            if(!entries.containsKey(target))return;
            var copy=new HashMap<>(entries);copy.remove(target);entries=Map.copyOf(copy);
        }
        @Override public synchronized void close() { closed=true;entries=Map.of();ACTIVE.compareAndSet(this,null); }
    }
}
