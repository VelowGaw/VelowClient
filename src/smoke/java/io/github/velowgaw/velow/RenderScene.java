package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.EquipmentSlot;
import io.github.velowgaw.velow.mixin.UploadAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

/** Development-only ABBA comparison in the normal world render loop. */
final class RenderScene {
    private static final int ITEMS = 256, WARMUP = 20, SAMPLES = 60;
    private static final int PLAYERS = 48;
    private static final Settings.Option[] SCENES = {Settings.Option.DROPS, Settings.Option.CROWD,
            Settings.Option.GEAR, Settings.Option.MARKS, Settings.Option.CHUNKS, Settings.Option.STACKS};
    private final StringBuilder report = new StringBuilder("Flat world; 720x480; ABBA; software rendering\n");
    private final long[][] intervals = new long[2][SAMPLES * 2];
    private final int[] counts = new int[2];
    private final long[] skipped = new long[2];
    private MinecraftClient client;
    private StackRenderScene repeat;
    private int scene, phase, frame, before, drained, traveled;
    private int targetChunk;
    private long previous;
    private boolean diagnosticPending;
    private int diagnosticAttempts,diagnosticStable;
    private Runnable diagnosticInput;
    private java.util.function.IntSupplier diagnosticLimit;

    void register() {
        WorldRenderEvents.START.register(context -> {
            if (client != null) before = scene == 5 ? 0 : counter();
        });
        WorldRenderEvents.END.register(context -> {
            if (client != null) recordFrame();
        });
    }

    void start(MinecraftClient game) {
        client = game;
        if(StackRenderScene.diagnosticsRequested()){
            if(!VelowClient.gameVersion().equals("1.21.4"))throw new AssertionError("Stack diagnostics require 1.21.4 or the native 26.3 driver");
            game.options.getEnableVsync().setValue(false);game.options.getMaxFps().setValue(260);
            game.options.getViewDistance().setValue(3);game.options.getSimulationDistance().setValue(5);
            game.options.getGuiScale().setValue(2);game.options.pauseOnLostFocus=false;
            game.getWindow().setWindowedSize(1920,1080);game.onResolutionChanged();
            prepareDiagnosticLimiter();
            diagnosticInput.run();
            net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(active->{
                if(client!=null&&diagnosticInput!=null)diagnosticInput.run();
            });
            scene=5;diagnosticPending=true;
            return;
        }
        addItems(game,6);
        configure();
    }

    private static void addItems(MinecraftClient game, int distance) {
        var eye = game.gameRenderer.getCamera().getPos();
        var pos = eye.add(game.player.getRotationVec(1).multiply(distance));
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
    }

    static OtherClientPlayerEntity player(MinecraftClient game, int i, double lateral, double distance) {
        var npc = new ScenePlayer(game.world, new GameProfile(new UUID(77, i + 1), "Velow" + i));
        var forward = game.player.getRotationVec(1);
        var pos = game.player.getPos().add(forward.multiply(distance)).add(forward.z * lateral, 0, -forward.x * lateral);
        npc.refreshPositionAndAngles(pos.x, pos.y, pos.z, game.player.getYaw() + 180, 0);
        npc.setId(-3000 - i);
        npc.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        npc.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        add(game.world, npc);
        return npc;
    }

    private static void add(ClientWorld world, Entity item) {
        try {
            try { ClientWorld.class.getMethod("method_53875", Entity.class).invoke(world, item); }
            catch (NoSuchMethodException oldApi) {
                if (item instanceof AbstractClientPlayerEntity) {
                    ClientWorld.class.getMethod("method_18107", int.class, AbstractClientPlayerEntity.class).invoke(world, item.getId(), item);
                } else ClientWorld.class.getMethod("method_2942", int.class, Entity.class).invoke(world, item.getId(), item);
            }
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
    }

    private boolean enabled() { return phase == 1 || phase == 2; }

    private int counter() {
        return switch (scene) {
            case 0 -> VelowClient.BUDGET.pendingDraws();
            case 1 -> VelowClient.BUDGET.pendingSimplified();
            case 2, 3 -> VelowClient.BUDGET.pendingDraws();
            case 5 -> VelowClient.BUDGET.frameCopies();
            default -> VelowClient.BUDGET.pendingPaced();
        };
    }

    private void configure() {
        VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
        if (enabled()) VelowClient.SETTINGS.step(SCENES[scene], 1);
        VelowClient.BUDGET.reset();
        Crowd.tick(client);
        frame = 0;
        if (SCENES[scene] == Settings.Option.CHUNKS) rebuild();
    }

    private void rebuild() {
        var pos = client.player.getBlockPos();
        // Refresh visible terrain sections through the game's normal mesh builder.
        client.worldRenderer.scheduleBlockRenders(pos.getX() - 32, pos.getY() - 3, pos.getZ() - 32,
                pos.getX() + 32, pos.getY() + 3, pos.getZ() + 32);
    }

    private void recordFrame() {
        if(diagnosticPending){
            if(++diagnosticAttempts>1200)throw new AssertionError("Diagnostic scene did not become active at Full HD");
            if(!diagnosticActive()||client.getWindow().getFramebufferWidth()!=1920||client.getWindow().getFramebufferHeight()!=1080){
                diagnosticStable=0;return;
            }
            if(++diagnosticStable<20)return;
            addItems(client,8);
            repeat=new StackRenderScene(false,diagnosticProbe());
            diagnosticPending=false;
            return;
        }
        if (client.player == null || !client.player.isAlive()) throw new AssertionError("Test observer lost: scene=" + scene + ", frame=" + frame);
        if (scene == SCENES.length) { checkDrain(); return; }
        if (repeat!=null) {
            repeat.record();
            if(repeat.done()){
                if(StackRenderScene.diagnosticsRequested()){
                    repeat.write();client.scheduleStop();client=null;return;
                }
                repeat.appendTo(report);
                finishStacks();
                scene++;frame=0;
            }
            return;
        }
        long now = System.nanoTime();
        if (++frame > WARMUP) {
            int group = enabled() ? 1 : 0;
            intervals[group][counts[group]++] = now - previous;
            int events = counter() - before;
            if (scene == 5 && events != group * 3 * ITEMS) throw new AssertionError("Stack copies this frame: " + events);
            skipped[group] += events;
        }
        previous = now;
        if (frame < WARMUP + SAMPLES) {
            if (SCENES[scene] == Settings.Option.CHUNKS && frame % 5 == 0) rebuild();
            return;
        }
        System.out.println("Scene " + SCENES[scene] + " " + phase + ": " + client.worldRenderer.getEntitiesDebugString());
        if (++phase < 4) { configure(); return; }
        for (int i = 0; i < 2; i++) {
            long[] sample = intervals[i];
            report.append("raw_ns ").append(SCENES[scene]).append('=').append(i).append(' ').append(Arrays.toString(sample)).append('\n');
            Arrays.sort(sample);
            report.append(String.format(Locale.ROOT, "%s=%d; frames=%d; events=%d; p50=%.3f ms; p95=%.3f ms%n",
                    SCENES[scene], i, counts[i], skipped[i], (sample[SAMPLES - 1] + sample[SAMPLES]) / 2e6,
                    sample[(int)Math.ceil(sample.length * 0.95) - 1] / 1e6));
        }
        System.out.println("Measured " + SCENES[scene] + " events: " + Arrays.toString(skipped));
        if (skipped[0] != 0 || skipped[1] == 0 || (scene == 0 && skipped[1] != (long)(ITEMS - 1) * counts[1])
                || (scene >= 1 && scene <= 3 && skipped[1] < counts[1] * 8L)) throw new AssertionError(report.toString());
        if (scene == 0) {
            for (int i = 0; i < ITEMS; i++) client.world.removeEntity(-2000 - i, Entity.RemovalReason.DISCARDED);
            for (int i = 0; i < PLAYERS; i++) player(client, i, (i % 12 - 5.5) * 1.15, 15 + i / 12 * 2);
            VelowClient.SETTINGS.step(Settings.Option.GEAR, 1);
            Crowd.tick(client);
            if (Crowd.hideGear(client.player.getId()) || !Crowd.hideGear(-3000)) throw new AssertionError("Gear safeguards");
            var test = client.world.getEntityById(-3000);
            client.targetedEntity = test;
            if (Crowd.hideGear(-3000)) throw new AssertionError("Targeted player");
            client.targetedEntity = null;
            test.setSneaking(true);
            if (Crowd.hideGear(-3000)) throw new AssertionError("Sneaking player");
            test.setSneaking(false);
            var old = test.getPos();
            test.setPosition(client.player.getPos());
            if (Crowd.hideGear(-3000)) throw new AssertionError("Nearby player");
            test.setPosition(old);
        } else if (scene == 2) {
            for (int i = 0; i < PLAYERS; i++) ((ScenePlayer)client.world.getEntityById(-3000 - i)).setStuckArrowCount(8);
        } else if (scene == 3) {
            for (int i = 0; i < PLAYERS; i++) client.world.removeEntity(-3000 - i, Entity.RemovalReason.DISCARDED);
        } else if (scene == 4) {
            addItems(client,8);
        } else if (scene == 5) {
            if (skipped[1] != 3L * ITEMS * counts[1]) throw new AssertionError("Unexpected stack copies: " + skipped[1]);
            repeat=new StackRenderScene(true);
            return;
        }
        phase = 0;
        Arrays.fill(skipped, 0);
        Arrays.fill(counts, 0);
        if (++scene < SCENES.length) { configure(); return; }
        frame = 0;
    }

    private void finishStacks(){
        for (int i=0;i<ITEMS;i++) {
            var item = (ItemEntity)client.world.getEntityById(-2000-i);
            if (item.getStack().getCount()!=64) throw new AssertionError("Stack size changed during rendering");
            client.world.removeEntity(-2000-i,Entity.RemovalReason.DISCARDED);
        }
        // Deterministic real-queue check in addition to the variable timing scene.
        VelowClient.SETTINGS.step(Settings.Option.CHUNKS, 1);
        var uploads = ((UploadAccess) client.worldRenderer.getChunkBuilder()).velow$uploads();
        for (int i = 0; i < 32; i++) {
            int expected = i;
            uploads.add(() -> { if (drained++ != expected) throw new AssertionError("Reordered upload"); });
        }
    }

    private void checkDrain() {
        if (traveled != 0) { travel(); return; }
        if (++frame == 1 && drained > 5) throw new AssertionError("Pacing bypassed: " + drained);
        if (frame > 90) throw new AssertionError("Stalled queue");
        if (drained < 32) return;
        report.append("32 FIFO probes drained in ").append(frame).append(" frames\n");
        move();
    }

    private void move() {
        var server = client.getServer();
        var id = client.player.getUuid();
        // Land in the center so that nearby mobs cannot push us over the edge of the chunk.
        targetChunk = client.player.getChunkPos().x + 1;
        double x = targetChunk * 16 + 8.5;
        server.execute(() -> {
            var p = server.getPlayerManager().getPlayer(id);
            p.requestTeleport(x, p.getY(), p.getZ());
        });
        traveled++;
        frame = 0;
    }

    private void travel() {
        var ground = client.player.getBlockPos().down();
        if (++frame > 600) throw new AssertionError("Chunk " + targetChunk + " not ready; ground=" + ground
                + ", block=" + client.world.getBlockState(ground) + ", ready=" + client.worldRenderer.isRenderingReady(ground)
                + ", " + client.worldRenderer.getChunksDebugString());
        if (frame < 8 || client.player.getChunkPos().x != targetChunk || client.world.getBlockState(ground).isAir()
                || !client.worldRenderer.isRenderingReady(ground)) return;
        if (traveled < 8) { move(); return; }
        report.append("Terrain ready at eight successive chunk crossings\n");
        try { Files.writeString(Path.of("scene.txt"), report); }
        catch (IOException ex) { throw new UncheckedIOException(ex); }
        client.scheduleStop();
        client = null;
    }

    private void prepareDiagnosticLimiter(){
        try{
            // 1.21.4 only. Intermediary names keep the shared driver compilable on older engines.
            Object limiter=client.getClass().getMethod("method_61964").invoke(client);
            var lookup=java.lang.invoke.MethodHandles.publicLookup();
            var input=lookup.unreflect(limiter.getClass().getMethod("method_61939")).bindTo(limiter);
            var update=lookup.unreflect(limiter.getClass().getMethod("method_61937")).bindTo(limiter);
            diagnosticInput=()->{try{input.invokeExact();}catch(Throwable failure){throw new AssertionError("Unable to refresh diagnostic input",failure);}};
            diagnosticLimit=()->{try{return (int)update.invokeExact();}catch(Throwable failure){throw new AssertionError("Unable to read actual diagnostic limiter",failure);}};
        }catch(ReflectiveOperationException failure){throw new AssertionError("Missing 1.21.4 inactivity limiter probe",failure);}
    }
    private boolean diagnosticActive(){
        return client.world!=null&&client.player!=null&&client.player.isAlive()
                &&client.currentScreen==null&&client.getOverlay()==null&&client.isWindowFocused()&&!client.isPaused()
                &&client.gameRenderer.getCamera().isReady()&&!client.options.getEnableVsync().getValue()
                &&client.options.getMaxFps().getValue()==260&&client.options.getGuiScale().getValue()==2
                &&client.options.getViewDistance().getValue()==3&&client.options.getSimulationDistance().getValue()==5
                &&!client.options.pauseOnLostFocus;
    }
    private StackRenderScene.Probe diagnosticProbe(){
        return new StackRenderScene.Probe(){
            public boolean active(){return diagnosticActive();}
            public int fpsLimit(){return diagnosticLimit.getAsInt();}
            public String limiterReason(){return "LEGACY_ACTIVE";}
            public int width(){return client.getWindow().getFramebufferWidth();}
            public int height(){return client.getWindow().getFramebufferHeight();}
            public void verifyItems(){
                for(int i=0;i<ITEMS;i++){
                    if(!(client.world.getEntityById(-2000-i) instanceof ItemEntity item)
                            ||item.getStack().getCount()!=64||!item.getStack().isOf(Items.STONE)
                            ||!item.isOnGround()||item.getVelocity().lengthSquared()!=0)
                        throw new AssertionError("Lost, moved or changed diagnostic stack: "+i);
                }
            }
        };
    }
}
