package io.github.velowgaw.velow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import static io.github.velowgaw.velow.Settings.Option.*;
import static io.github.velowgaw.velow.VelowClient.*;

public final class Crowd {
    private static boolean busy;
    private static Object world;
    static void tick(Minecraft client) {
        if (world != client.level) { world = client.level; busy = false; }
        if (client.level == null || client.player == null || !SETTINGS.enabled(CROWD) && !SETTINGS.enabled(GEAR)) { busy = false; return; }
        int count = 0;
        for (var p : client.level.players()) if (p != client.player && !p.isSpectator() && !p.isInvisible()
                && p.distanceToSqr(client.player) <= 48 * 48 && ++count >= 8) break;
        busy = count >= (busy ? 5 : 8);
    }
    public static boolean reduce(Entity entity,Settings.Option option) {
        if (!busy || !SETTINGS.enabled(option) || !(entity instanceof AbstractClientPlayer p)) return false;
        var c = Minecraft.getInstance();
        if (p == c.player || p == c.getCameraEntity() || p == c.crosshairPickEntity || p.isSpectator()
                || p.isCrouching() || p.isInvisible() || c.shouldEntityAppearGlowing(p)) return false;
        var camera = c.gameRenderer.mainCamera();
        int range = option == GEAR ? 14 - BUDGET.tier() * 2 : 6 - BUDGET.tier();
        return camera.isInitialized() && p.distanceToSqr(camera.position()) > range * range;
    }
    public static boolean reduce(int id,Settings.Option option) {
        if (!busy || !SETTINGS.enabled(option)) return false;
        var level = Minecraft.getInstance().level;
        return level != null && reduce(level.getEntity(id),option);
    }
}
