package io.github.velowgaw.velow;


import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Server-thread roster. Only participants receive announcements. */
final class Presence {
    interface Sender { void send(UUID recipient, UUID member, boolean active); }
    private final Set<UUID> members = new HashSet<>();

    void update(UUID id, boolean active, Sender sender) {
        if (active) {
            if (members.contains(id)) return;
            for (UUID peer : members) {
                sender.send(peer, id, true);
                sender.send(id, peer, true);
            }
            members.add(id);
        } else {
            if (!members.remove(id)) return;
            for (UUID peer : members) sender.send(peer, id, false);
        }
        sender.send(id, id, active); // final acknowledgement after the snapshot
    }

    void clear() { members.clear(); }
}
