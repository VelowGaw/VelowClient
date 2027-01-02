package io.github.velowgaw.velow;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BadgeSignalTest {
    private final BadgeSignal sender = new BadgeSignal(), viewer = new BadgeSignal();
    private final Object entry = new Object();
    private final UUID id = UUID.randomUUID();

    private void sample(int parts) {
        viewer.observe(id, entry, parts);
        viewer.advance(key -> entry);
    }

    private void announce() {
        for (int tick = 0; tick < 60; tick++) {
            sender.observe(id, entry, 0);
            sender.advance(key -> entry);
            sample((byte)sender.modelParts(127));
        }
        assertTrue(viewer.known(id, entry));
    }

    @Test void skinLayersSurviveAndOneAnnouncementReachesTheWholeCrowd() {
        UUID[] players = new UUID[100];
        for (int i = 0; i < players.length; i++) players[i] = UUID.randomUUID();
        int edges = 0;
        for (int tick = 0; tick < 400; tick++) {
            for (UUID player : players) sender.observe(player, entry, 0);
            if (sender.advance(key -> entry)) edges++;
            for (int mask = 0; mask < 128; mask++) assertEquals(mask, sender.modelParts(mask) & 127);
        }
        assertEquals(4, edges);
        assertEquals(127, sender.modelParts(127));
    }

    @Test void ignoresOrdinaryPlayersOtherMarkersAndIncompleteAnnouncements() {
        for (int i = 0; i < 600; i++) sample(i & 127);
        for (int i = 0; i < 600; i++) sample(255);
        for (int i = 0; i < 60; i++) sample(i >= 10 && i < 16 ? 128 : 0);
        assertFalse(viewer.known(id, entry));
        assertFalse(viewer.known(UUID.randomUUID(), entry));
    }

    @Test void delayedEdgesWithAnIntactSignatureStillCountOnce(){
        for(int t=0;t<60;t++){
            int bit=t>=4 && t<14 || t>=28 && t<36?128:0;
            viewer.observe(id,entry,bit);sample(bit);
        }
        assertTrue(viewer.known(id,entry));assertEquals(1,viewer.detected());
        viewer.advance(key->entry);assertEquals(0,viewer.detected());
        assertTrue(viewer.known(id,entry));viewer.clear();assertFalse(viewer.known(id,entry));
    }

    @Test void fixedHighAndShortOrStretchedWholePatternsDoNotIdentifyPlayers(){
        for(int t=0;t<60;t++)sample(t>=4 && t<6 || t>=14 && t<20?128:0);
        for(int t=0;t<60;t++)sample(t>=4 && t<14 || t>=34 && t<52?128:0);
        assertFalse(viewer.known(id,entry));assertEquals(0,viewer.detected());
    }

    @Test void knownPlayerRemainsInTabUntilTimeoutOrEntryReplacement() {
        announce();
        for (int i = 0; i < 500; i++) viewer.advance(key -> entry);
        assertTrue(viewer.known(id, entry));
        assertFalse(viewer.known(id, new Object()));
        for (int i = 0; i < 500; i++) viewer.advance(key -> entry);
        assertFalse(viewer.known(id, entry));
    }

    @Test void disconnectOrOptOutResetsBothDirections() {
        announce();
        viewer.clear();
        assertFalse(viewer.known(id, entry));
        for (int i = 0; i < 13; i++) sample(0);
        assertEquals(128, viewer.modelParts(0));
        assertTrue(viewer.clear());
        for (int i = 0; i < 800; i++) assertFalse(viewer.advance(key -> null));
        assertEquals(0, viewer.modelParts(0));
    }

    @Test void interruptedAnnouncementDoesNotResumeForANewArrival() {
        for (int i = 0; i < 13; i++) sample(0);
        assertEquals(128, viewer.modelParts(0));
        assertTrue(viewer.advance(key -> null));
        for (int i = 0; i < 100; i++) {
            sample(0);
            assertEquals(0, viewer.modelParts(0));
        }
    }

    @Test void tabEntryReplacementStillWorksWhenThePeerCacheIsFull() {
        announce();
        for (int i = 0; i < 4095; i++) viewer.observe(UUID.randomUUID(),entry,0);
        Object replacement = new Object();
        viewer.observe(id,replacement,0);
        assertFalse(viewer.known(id,entry));
        assertFalse(viewer.known(id,replacement));
        // A complete fresh signature is needed, rather than inheriting the old UUID's badge.
        for (int tick = 0; tick < 60; tick++) {
            int bit = tick >= 4 && tick < 10 || tick >= 24 && tick < 36 ? 128 : 0;
            viewer.observe(id,replacement,bit);
            viewer.advance(key -> key.equals(id) ? replacement : entry);
        }
        assertTrue(viewer.known(id,replacement));
    }
}
