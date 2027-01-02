"""Mechanical API adapter for tick-owned utilities; the feature logic has a single source."""
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[1]
source = (root / 'src/main/java/io/github/velowgaw/velow/ClientTools.java').read_text()
replacements = {
    'net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper': 'net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper',
    'net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback': 'net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry',
    'net.minecraft.client.MinecraftClient': 'net.minecraft.client.Minecraft',
    'net.minecraft.client.option.KeyBinding': 'net.minecraft.client.KeyMapping',
    'net.minecraft.client.util.InputUtil': 'com.mojang.blaze3d.platform.InputConstants',
    'net.minecraft.entity.EquipmentSlot': 'net.minecraft.world.entity.EquipmentSlot',
    'net.minecraft.util.hit.EntityHitResult': 'net.minecraft.world.phys.EntityHitResult',
    'import org.lwjgl.glfw.GLFW;': '',
    'MinecraftClient': 'Minecraft', 'KeyBindingHelper': 'KeyMappingHelper', 'KeyBinding': 'KeyMapping',
    'registerKeyBinding': 'registerKeyMapping',
    'InputUtil.Type.KEYSYM': 'InputConstants.Type.KEYBOARD',
    'InputUtil.Type.MOUSE.createFromCode(button)': 'InputConstants.Type.MOUSE.getOrCreate(button)',
    # SDL keyboard keys are scancodes, not GLFW keycodes. In particular -1 would
    # index outside SDL's key-state buffer when Minecraft grabs the mouse.
    'GLFW.GLFW_KEY_UNKNOWN': 'InputConstants.UNKNOWN.getValue()',
    'GLFW.GLFW_KEY_C': 'InputConstants.KEY_C',
    'GLFW.GLFW_PRESS': 'InputConstants.PRESS',
    'GLFW.GLFW_RELEASE': 'InputConstants.RELEASE',
    'public static void zoomKey(int key,int scan,int action)': 'public static void zoomKey(net.minecraft.client.input.KeyEvent key,int action)',
    'zoom.matchesKey(key,scan)': 'zoom.matches(key)',
    '"category.velowclient"': 'category',
    'public static void init() {': 'public static void init() {\n        var category=KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("velowclient","utilities"));',
    'HudRenderCallback.EVENT.register((g,delta) -> io.github.velowgaw.velow.ui.HudOverlay.render(g))':
        'HudElementRegistry.addLast(net.minecraft.resources.Identifier.fromNamespaceAndPath("velowclient","hud"),(g,delta) -> io.github.velowgaw.velow.ui.HudOverlay.render(g))',
    'c.getServer()': 'c.getSingleplayerServer()',
    'server.getSavePath(net.minecraft.util.WorldSavePath.ROOT)': 'server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)',
    'server.address': 'server.ip',
    'net.minecraft.util.Language': 'net.minecraft.locale.Language',
    'p.getYaw()': 'p.getYRot()',
    '.getNetworkHandler()': '.getConnection()', '.getString()': '.getString()',
    'net.minecraft.client.resource.language.I18n.translate': 'net.minecraft.client.resources.language.I18n.get',
    'net.minecraft.text.Text.translatable': 'net.minecraft.network.chat.Component.translatable',
    '.isPressed()': '.isDown()', '.wasPressed()': '.consumeClick()',
    'c.world': 'c.level', 'c.currentScreen': 'c.gui.screen()', 'c.getOverlay()': 'c.gui.overlay()', '.isWindowFocused()': '.isWindowActive()',
    'c.options.hudHidden': 'c.gui.hud.isHidden()',
    'c.options.getPerspective()==net.minecraft.client.option.Perspective.FIRST_PERSON': 'c.options.getCameraType()==net.minecraft.client.CameraType.FIRST_PERSON',
    '.sendChatMessage(': '.sendChat(',
    '.options.attackKey': '.options.keyAttack', '.options.useKey': '.options.keyUse',
    '.options.forwardKey': '.options.keyUp', '.options.leftKey': '.options.keyLeft',
    '.options.backKey': '.options.keyDown', '.options.rightKey': '.options.keyRight',
    '.options.sprintKey': '.options.keySprint', '.options.sneakKey': '.options.keyShift',
    '.options.jumpKey': '.options.keyJump', '.getRegistryKey().getValue()': '.dimension().identifier()',
    '.crosshairTarget': '.hitResult', '.getEyePos()': '.getEyePosition()', '.getPos()': '.getLocation()',
    '.isSneaking()': '.isShiftKeyDown()', '.isTouchingWater()': '.isInWater()',
    '.getHungerManager()': '.getFoodData()', '.getAbilities().allowFlying': '.getAbilities().mayfly',
    '.setSneaking(': '.setShiftKeyDown(', '.getMainHandStack()': '.getMainHandItem()',
    '.isDamageable()': '.isDamageableItem()', '.getDamage()': '.getDamageValue()', '.getName()': '.getHoverName()',
    '.getCurrentFps()': '.getFps()', '.getBlockX()': '.getBlockX()',
    '.getHorizontalFacing().asString()': '.getDirection().getSerializedName()',
    '.getVelocity().horizontalLength()': '.getDeltaMovement().horizontalDistance()',
    '.getPlayerListEntry(': '.getPlayerInfo(', '.getUuid()': '.getUUID()', '.getLatency()': '.getLatency()',
    '.getTimeOfDay()': '.getOverworldClockTime()', '.getBlockPos()': '.blockPosition()',
    '.getKey().map(k->k.getValue().getPath()': '.unwrapKey().map(k->k.identifier().getPath()',
    '.isInSingleplayer()': '.hasSingleplayerServer()', '.getCurrentServerEntry()': '.getCurrentServer()',
    '.getResourcePackManager().getEnabledProfiles()': '.getResourcePackRepository().getSelectedIds()',
    '.getEquippedStack(': '.getItemBySlot(', '.getStatusEffects()': '.getActiveEffects()',
    'net.minecraft.network.chat.Component.translatable(effect.getTranslationKey())': 'effect.getEffect().value().getDisplayName()',
}
for old, new in replacements.items():
    source = source.replace(old,new)
out = Path(sys.argv[1]) / 'io/github/velowgaw/velow/ClientTools.java'
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text('// Generated from ClientTools.java; do not edit.\n'+source)
