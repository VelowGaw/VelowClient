package io.github.velowgaw.velow.modules;

import java.util.Locale;

/** Bounded game-message detector. Never reads player/private chat, never sends from a callback. */
public final class ChatActions {
    private long sendAt = Long.MAX_VALUE, cooldownUntil, quickUntil;
    private Object connection;
    private String last = "";

    public void reset(Object connection) {
        this.connection = connection; last = ""; sendAt = Long.MAX_VALUE; cooldownUntil = quickUntil = 0;
    }
    public void systemMessage(String message, long now, Object source, boolean optedIn) {
        if (!optedIn || source == null || source != connection || message == null || message.length() > 512) return;
        String text = message.strip().toLowerCase(Locale.ROOT);
        // Deliberately conservative: generic "gg", player chat and titles containing names do not trigger it.
        boolean ended = text.equals("victory!") || text.equals("defeat!") || text.equals("game over!")
                || text.equals("you won!") || text.equals("you lost!") || text.equals("permainan selesai!");
        if (!ended || text.equals(last) || now < cooldownUntil || sendAt != Long.MAX_VALUE) return;
        last = text; sendAt = now + 2_000_000_000L;
    }
    public String poll(long now, Object source, boolean optedIn, boolean active) {
        if (source != connection || !optedIn) { sendAt = Long.MAX_VALUE; return null; }
        if (now < sendAt) return null;
        long due = sendAt; sendAt = Long.MAX_VALUE;
        // Do not send a stale message after a menu, disconnect, pause or loss of focus.
        if (!active || now - due > 3_000_000_000L) return null;
        cooldownUntil = now + 30_000_000_000L; last = "";
        return "gg";
    }
    public String quick(String message,long now,boolean active) {
        if (!active || now < quickUntil) return null;
        String safe = Modules.safeMessage(message);
        if (safe.isEmpty()) return null;
        quickUntil = now + 3_000_000_000L; return safe;
    }
}
