package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/** Development-only ABBA comparison in the normal world render loop. */
final class RenderScene {
    private static final int ITEMS = 256, WARMUP = 15, SAMPLES = 30;
    private final long[][] intervals = new long[2][SAMPLES * 2];
    private final int[] counts = new int[2];
    private final long[] skipped = new long[2];
    private MinecraftClient client;
    private int phase, frame, before;
    private long previous;

    void register() {
        WorldRenderEvents.START.register(context -> {
            if (client != null) before = VelowClient.BUDGET.pendingDraws();
        });
        WorldRenderEvents.END.register(context -> {
            if (client != null) recordFrame();
        });
    }

    void start(MinecraftClient game) {
        client = game;
        var eye = game.gameRenderer.getCamera().getPos();
        var pos = eye.add(game.player.getRotationVec(1).multiply(6));
        for (int i = 0; i < ITEMS; i++) {
            // Pin position for identical work each frame. Never send these entities to the server.
            var item = new ItemEntity(game.world, pos.x, pos.y - 0.3, pos.z, new ItemStack(Items.STONE, 64)) {
                @Override public void tick() { }
            };
            item.setVelocity(0, 0, 0);
            item.setOnGround(true);
            item.setId(-2000 - i);
            add(game.world, item);
        }
        configure();
    }

    private static void add(ClientWorld world, Entity item) {
        try {
            try { ClientWorld.class.getMethod("addEntity", Entity.class).invoke(world, item); }
            catch (NoSuchMethodException oldApi) {
                ClientWorld.class.getMethod("addEntity", int.class, Entity.class).invoke(world, item.getId(), item);
            }
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
    }

    private boolean enabled() { return phase == 1 || phase == 2; }

    private void configure() {
        VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
        if (enabled()) VelowClient.SETTINGS.step(Settings.Option.DROPS, 1);
        VelowClient.BUDGET.reset();
        frame = 0;
    }

    private void recordFrame() {
        long now = System.nanoTime();
        if (++frame > WARMUP) {
            int group = enabled() ? 1 : 0;
            intervals[group][counts[group]++] = now - previous;
            skipped[group] += VelowClient.BUDGET.pendingDraws() - before;
        }
        previous = now;
        if (frame < WARMUP + SAMPLES) return;
        System.out.println("Scene " + phase + ": " + client.worldRenderer.getEntitiesDebugString());
        if (++phase < 4) { configure(); return; }
        StringBuilder report = new StringBuilder("Flat world; 256 fixed stacks of stone; 720x480; ABBA; software rendering\n");
        for (int i = 0; i < 2; i++) {
            long[] sample = intervals[i];
            Arrays.sort(sample);
            report.append(String.format(Locale.ROOT, "DROPS=%d; frames=%d; skipped=%d; p50=%.3f ms; p95=%.3f ms%n",
                    i, counts[i], skipped[i], (sample[29] + sample[30]) / 2e6, sample[56] / 1e6));
        }
        System.out.print(report);
        if (skipped[0] != 0 || skipped[1] != (long)(ITEMS - 1) * counts[1]) throw new AssertionError(report.toString());
        try { Files.writeString(Path.of("scene.txt"), report); }
        catch (IOException ex) { throw new UncheckedIOException(ex); }
        client.scheduleStop();
        client = null;
    }
}
