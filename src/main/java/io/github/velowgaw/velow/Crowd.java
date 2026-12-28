package io.github.velowgaw.velow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;

import static io.github.velowgaw.velow.Settings.Option.*;
import static io.github.velowgaw.velow.VelowClient.*;

/** Count once per game tick, never once per rendered player. Hysteresis avoids detail flicker. */
public final class Crowd {
    private static boolean busy;
    private static Object world;

    private Crowd() { }

    static void tick(MinecraftClient client) {
        if (world != client.world) { world = client.world; busy = false; }
        if (client.world == null || client.player == null || (!SETTINGS.enabled(CROWD) && !SETTINGS.enabled(GEAR))) {
            busy = false;
            return;
        }
        int count = 0;
        for (var p : client.world.getPlayers()) {
            if (p != client.player && !p.isSpectator() && !p.isInvisible() && p.squaredDistanceTo(client.player) <= 48 * 48
                    && ++count >= 8) break;
        }
        busy = count >= (busy ? 5 : 8);
    }

    public static boolean reduce(Entity entity, Settings.Option option) {
        if (!busy || !SETTINGS.enabled(option) || !(entity instanceof AbstractClientPlayerEntity player)) return false;
        var client = MinecraftClient.getInstance();
        if (player == client.player || player == client.getCameraEntity() || player == client.targetedEntity
                || player.isSpectator() || player.isSneaking() || player.isInvisible() || client.hasOutline(player)) return false;
        var camera = client.gameRenderer.getCamera();
        int range = option == GEAR ? 14 - BUDGET.tier() * 2 : 6 - BUDGET.tier();
        return camera.isReady() && player.squaredDistanceTo(camera.getPos()) > range * range;
    }

    public static boolean hideGear(int id) {
        return reduce(id, GEAR);
    }

    public static boolean reduce(int id, Settings.Option option) {
        if (!busy || !SETTINGS.enabled(option)) return false;
        var level = MinecraftClient.getInstance().world;
        return level != null && reduce(level.getEntityById(id), option);
    }
}
