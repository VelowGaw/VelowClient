package io.github.velowgaw.velow;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/** Shared session-local discovery without a server relay. All times are client ticks. */
final class BadgeSignal {
    // Preserve all seven displayed skin parts. Only a complete, timed announcement counts.
    private static final int MARK = 0x80;
    private static final int SHORT = 6, GAP = 14, LONG = 12;
    private static final int SETTLE = 12, COOLDOWN = 160, REFRESH = 400, EXPIRY = 1000;
    private final Map<UUID, Peer> peers = new HashMap<>();
    private long now, next = Long.MAX_VALUE, start = -REFRESH;
    private boolean audience, announcing, high;
    private int detected,observed;

    private static final class Peer {
        final Object listing;
        long seen = -2, edge, expires, first;
        boolean high;
        int phase;

        Peer(Object listing) { this.listing = listing; }

        void sample(long now, boolean bit) {
            // A fixed high bit (other mods and some NPC skins) is not a VelowClient announcement.
            if (seen != now - 1) {
                phase = 0;
            } else if (bit != high) {
                long length = now - edge;
                if (bit) {
                    phase = phase == 2 && Math.abs(length - GAP) <= 6 ? 3 : 1;
                    if(phase==1)first=now;
                } else {
                    // Delayed delivery of an edge shortens the following segment. Check the
                    // whole duration as well as each part, keeping the v1.6 wire pattern.
                    if (phase == 3 && Math.abs(length - LONG) <= 6
                            && Math.abs(now-first-(SHORT+GAP+LONG))<=7) expires = now + EXPIRY;
                    phase = phase == 1 && Math.abs(length - SHORT) <= 4 ? 2 : 0;
                }
            }
            if (high != bit) edge = now;
            high = bit;
            seen = now;
        }
    }

    void observe(UUID id, Object listing, int parts) {
        if (listing == null) return;
        Peer peer = peers.get(id);
        if (peer == null || peer.listing != listing) {
            // Replacement is not growth: a refreshed TAB entry must not get stuck at capacity.
            if (peer == null && peers.size() >= 4096) return;
            peer = new Peer(listing);
            peers.put(id, peer);
        }
        if (peer.seen < now - 1) next = Math.min(next, Math.max(start + COOLDOWN, now + SETTLE));
        audience = true;
        if(peer.seen==now)return;
        peer.sample(now, (parts & MARK) != 0);
        if(peer.expires>now+1)observed++;
    }

    // One announcement for the whole group, including when many players arrive together.
    boolean advance(Function<UUID, ?> listing) {
        if (now % 20 == 0) peers.entrySet().removeIf(e -> {
            Peer p = e.getValue();
            return p.listing != listing.apply(e.getKey()) || (p.seen < now && p.expires <= now);
        });
        if (!audience) {
            next = Long.MAX_VALUE;
            announcing = false;
        }
        if (now >= next) {
            start = now;
            next = now + REFRESH;
            announcing = true;
        }
        long t = now++ - start;
        if (t >= SHORT + GAP + LONG) announcing = false;
        boolean bit = announcing && (t < SHORT || t >= SHORT + GAP);
        detected=observed;observed=0;
        audience = false;
        boolean changed = bit != high;
        high = bit;
        return changed;
    }

    int modelParts(int original) { return high ? original | MARK : original; }
    int detected(){return detected;}

    boolean known(UUID id, Object listing) {
        Peer p = peers.get(id);
        return p != null && p.listing == listing && p.expires > now;
    }

    boolean clear() {
        boolean restore = high;
        peers.clear();
        now = 0;
        start = -REFRESH;
        next = Long.MAX_VALUE;
        audience = announcing = high = false;
        detected=observed=0;
        return restore;
    }
}
