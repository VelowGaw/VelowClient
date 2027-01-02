package io.github.velowgaw.velow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import static io.github.velowgaw.velow.Settings.Option.*;
import static io.github.velowgaw.velow.VelowClient.*;

/** 26.3 extraction-side coalescing. World entities and their simulation are never modified. */
public final class Optimizer {
    private static final SpatialIndex VISUALS = new SpatialIndex(4096), AUDIO = new SpatialIndex(256);
    private static boolean drops,items,carts,stands,shots,decorations,enabled;
    public static void beginFrame() {
        drops = SETTINGS.enabled(DROPS); items = SETTINGS.enabled(ITEMS); carts = SETTINGS.enabled(CARTS);
        stands = SETTINGS.enabled(STANDS); shots = SETTINGS.enabled(PROJECTILES); decorations = SETTINGS.enabled(DECOR);
        enabled = drops || items || carts || stands || shots || decorations;
        if (enabled) VISUALS.begin();
    }
    public static void beginTick() { AUDIO.begin(); }
    public static int stackCopies(ItemEntity item, int original) {
        if (original <= 2 || !SETTINGS.enabled(STACKS) || !item.onGround()) return original;
        var client = Minecraft.getInstance();
        var camera = client.gameRenderer.mainCamera();
        if (!camera.isInitialized() || item.level() != client.level) return original;
        double distance = item.distanceToSqr(camera.position());
        if (!(distance > 36) || !Double.isFinite(distance)) return original;
        var velocity = item.getDeltaMovement();
        double speed = velocity.horizontalDistanceSqr();
        if (speed > .0004 || Math.abs(velocity.y) > .12) return original;
        var stack = item.getItem();
        if (stack.isEmpty() || !stack.getComponentsPatch().isEmpty() || item.hasCustomName() || item.isVehicle()
                || item.isPassenger() || item.isOnFire() || item.isInvisible() || client.shouldEntityAppearGlowing(item)) return original;
        return BUDGET.stackCopies(original, distance, speed, velocity.y);
    }
    public static boolean skip(Entity e,double cameraX,double cameraY,double cameraZ) {
        if (!enabled) return false;
        var type = e.getType();
        boolean drop = (drops || items) && (e instanceof ItemEntity || e instanceof ExperienceOrb);
        boolean decor = !drop && decorations && (type == EntityTypes.ITEM_FRAME || type == EntityTypes.GLOW_ITEM_FRAME || type == EntityTypes.PAINTING);
        boolean cart = !drop && carts && (e instanceof AbstractMinecart || e instanceof PrimedTnt);
        if (!drop && !decor && !cart && !((stands || decorations) && e instanceof ArmorStand)
                && !(shots && e instanceof Projectile)) return false;
        double distance = e.distanceToSqr(cameraX,cameraY,cameraZ);
        if (!(distance > 16) || !Double.isFinite(distance) || (drop && !drops && !BUDGET.skipItem(distance))
                || e.hasCustomName() || e.isVehicle() || e.isPassenger() || e.isOnFire()
                || e.isInvisible() || Minecraft.getInstance().shouldEntityAppearGlowing(e)) return false;
        Object kind = type;
        int precision = 2,variant = 0;
        if (decor) return BUDGET.skipDecor(distance);
        if (drop) {
            if (e instanceof ItemEntity item) {
                var stack = item.getItem();
                if (stack.isEmpty() || !stack.getComponentsPatch().isEmpty()) return false;
                kind = stack.getItem();
            } else if (e instanceof ExperienceOrb orb) variant = orb.getIcon();
            if (BUDGET.skipItem(distance)) return true;
            var v = e.getDeltaMovement();
            if (!drops || !e.onGround() || !(v.horizontalDistanceSqr() <= .0004) || !(Math.abs(v.y) <= .12)) return false;
            precision = BUDGET.tier() == 0 ? 2 : 1;
        } else if (cart) {
            if (e.getDeltaMovement().lengthSqr() > .0025) return false;
            if (e instanceof AbstractMinecart minecart && minecart.getDisplayBlockState() != minecart.getDefaultDisplayBlockState()) return false;
            if (e instanceof MinecartTNT minecart) variant = minecart.getFuse();
            if (e instanceof PrimedTnt tnt) variant = tnt.getFuse();
            precision = 4;
        } else if (e instanceof ArmorStand armor) {
            if (armor.isMarker() || !empty(armor)) return false;
            if (BUDGET.skipDecor(distance)) return true;
            if (!stands) return false;
            precision = 8;
            variant = (armor.isSmall() ? 1 : 0) | (armor.showArms() ? 2 : 0) | Math.floorMod(Math.round(armor.getYRot() / 5),72) << 2;
        } else if (e instanceof Projectile) {
            if (distance < 64) return false;
            if (type != EntityTypes.ARROW && type != EntityTypes.SPECTRAL_ARROW) {
                var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                if (!id.getNamespace().equals("minecraft") || !id.getPath().equals("wind_charge")) return false;
            }
            var v = e.getDeltaMovement();
            int x = Mth.floor(v.x * 16),y = Mth.floor(v.y * 16),z = Mth.floor(v.z * 16);
            if (x < -512 || x > 511 || y < -512 || y > 511 || z < -512 || z > 511) return false;
            variant = (x + 512) << 20 | (y + 512) << 10 | z + 512;
            precision = 8;
        } else return false;
        boolean duplicate = VISUALS.duplicate(kind,variant,Mth.floor(e.getX() * precision),Mth.floor(e.getY() * precision),Mth.floor(e.getZ() * precision),e.getId());
        if (drop && duplicate) BUDGET.duplicateDrop();
        return duplicate;
    }
    private static boolean empty(ArmorStand stand) {
        return stand.getMainHandItem().isEmpty() && stand.getOffhandItem().isEmpty()
                && stand.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && stand.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                && stand.getItemBySlot(EquipmentSlot.LEGS).isEmpty() && stand.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }
    public static boolean skipSound(SoundInstance sound) {
        var client = Minecraft.getInstance();
        if (!client.isSameThread() || client.level == null || !SETTINGS.enabled(SOUNDS)) return false;
        var category = sound.getSource();
        if (category != SoundSource.BLOCKS && category != SoundSource.WEATHER && category != SoundSource.AMBIENT) return false;
        if (sound.isRelative() || sound.isLooping() || sound instanceof TickableSoundInstance) return false;
        var id = sound.getIdentifier();
        return id.getNamespace().equals("minecraft") && AUDIO.repeatedSound(id,category.ordinal(),Mth.floor(sound.getX()),Mth.floor(sound.getY()),Mth.floor(sound.getZ()));
    }
}
