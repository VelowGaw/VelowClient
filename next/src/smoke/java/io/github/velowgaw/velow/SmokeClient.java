package io.github.velowgaw.velow;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** CI-only, separate production test mod. Never packaged with the engine. */
public final class SmokeClient implements ClientModInitializer {
    private int tick,shown,worldTicks,captures;
    private boolean opened,creating,started,done;
    @Override public void onInitializeClient() {
        if (!"true".equals(System.getenv("GITHUB_ACTIONS")) || FabricLoader.getInstance().isDevelopmentEnvironment()) throw new AssertionError("Production CI only");
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }
    private void tick(Minecraft game) {
        if (done) return;
        if (++tick > 3600) throw new AssertionError("26.3 timeout: " + game.gui.screen());
        if (game.gui.overlay() != null) return;
        var screen = game.gui.screen();
        if (!opened && screen instanceof TitleScreen) {
            for (var option : Settings.Option.values()) if (VelowClient.SETTINGS.enabled(option) != (option == Settings.Option.BADGES))
                throw new AssertionError("Fresh setting: " + option);
            game.getWindow().setWindowed(1280,720);
            shift(game);
            if (!(game.gui.screen() instanceof VelowScreen)) throw new AssertionError("Right Shift did not open menu");
            opened = true;
        } else if (!creating && screen instanceof VelowScreen) {
            shown++;
            if (shown == 10) press(screen,"Optimizer");
            if (shown == 15) capture(game,"optimizer.png");
            if (shown == 20) press(screen,"Players");
            if (shown == 25) capture(game,"players.png");
            if (shown == 30) press(screen,"Appearance");
            if (shown >= 35 && shown < 75 && shown % 5 == 0) {
                var theme = Appearance.Theme.values()[(shown - 35) / 5];
                press(screen,theme.name().substring(0,1) + theme.name().substring(1).toLowerCase(java.util.Locale.ROOT));
            }
            if (shown >= 37 && shown < 77 && (shown - 37) % 5 == 0) capture(game,"theme-" + VelowClient.LOOK.theme().name().toLowerCase(java.util.Locale.ROOT) + ".png");
            if (shown == 80) {
                press(screen,"Slate"); press(screen,"Profiles"); press(screen,"Mobile");
                if (VelowClient.BUDGET.cap(120,true,false) != 45) throw new AssertionError("Mobile cap");
                press(screen,"Vanilla");
                creating = true; shift(game);
            }
        } else if (creating && !started && screen instanceof TitleScreen) {
            started = true;
            CreateWorldScreen.openFresh(game,() -> game.gui.setScreen(screen));
        } else if (screen instanceof CreateWorldScreen create) {
            var ui = create.getUiState();
            ui.setName("Velow CI"); ui.setSeed("147"); ui.setGenerateStructures(false); ui.setDifficulty(Difficulty.PEACEFUL);
            ui.setWorldType(ui.getNormalPresetList().stream().filter(t -> t.preset() != null && t.preset().is(WorldPresets.FLAT)).findFirst().orElseThrow());
            press(create,net.minecraft.network.chat.Component.translatable("selectWorld.create").getString());
        } else if (game.level != null && game.player != null && screen == null) {
            if (++worldTicks < 40) return;
            checkWorld(game);
            if (captures < 10) return;
            try { Files.writeString(Path.of("world-check.txt"),"Java " + Runtime.version().feature() + "\nEngine 26.3\nNative UI, themes, defaults, world, item coalescing and particles passed\n"); }
            catch (IOException e) { throw new UncheckedIOException(e); }
            done = true; game.stop();
        }
    }
    private void capture(Minecraft game,String name) {
        Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(),image -> {
            try (image) { image.writeToFile(Path.of(name)); captures++; }
            catch (IOException e) { throw new UncheckedIOException(e); }
        });
    }
    private static void checkWorld(Minecraft game) {
        var camera = game.gameRenderer.mainCamera();
        var pos = camera.position();
        for (var profile : new Settings.Profile[]{Settings.Profile.VANILLA,Settings.Profile.BOOST}) {
            VelowClient.SETTINGS.apply(profile); VelowClient.BUDGET.reset(); Optimizer.beginFrame();
            int accepted = 0;
            for (int i = 0; i < 128; i++) {
                var item = new ItemEntity(game.level,pos.x + 6,pos.y,pos.z,new ItemStack(Items.STONE));
                // 26.3 assigns IDs when entities enter a level, not in their constructor.
                // These isolated render fixtures are deliberately never added to the world.
                item.setId(-10_000 - i);
                item.setOnGround(true); item.setDeltaMovement(0,0,0);
                if (!Optimizer.skip(item,pos.x,pos.y,pos.z)) accepted++;
                if (i == 0 && Optimizer.skip(item,pos.x,pos.y,pos.z))
                    throw new AssertionError("Representative hidden on a repeated visibility check");
            }
            if (accepted != (profile == Settings.Profile.VANILLA ? 128 : 1)) throw new AssertionError("Items: " + profile + " " + accepted);
            if (profile == Settings.Profile.BOOST && game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x + 36,pos.y,pos.z,0,0,0) != null)
                throw new AssertionError("Distant smoke not filtered");
            if (game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x + 2,pos.y,pos.z,0,0,0) == null) throw new AssertionError("Nearby smoke filtered");
        }
    }
    private static void shift(Minecraft game) {
        var event = new KeyEvent(InputConstants.KEY_RSHIFT,0,0);
        game.keyboardHandler.keyPress(game.getWindow().handle(),InputConstants.PRESS,event);
        game.keyboardHandler.keyPress(game.getWindow().handle(),InputConstants.RELEASE,event);
    }
    private static void press(Screen screen,String name) {
        var button = screen.children().stream().filter(c -> c instanceof AbstractButton b && b.getMessage().getString().equals(name))
                .map(c -> (AbstractButton)c).findFirst().orElseThrow(() -> new AssertionError("Missing control: " + name));
        button.onPress(new KeyEvent(InputConstants.KEY_RETURN,0,0));
    }
}
