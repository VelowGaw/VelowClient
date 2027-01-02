package io.github.velowgaw.velow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.TickableSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;

import static io.github.velowgaw.velow.Settings.Option.*;
import static io.github.velowgaw.velow.VelowClient.BUDGET;
import static io.github.velowgaw.velow.VelowClient.SETTINGS;

/** Coalesce identical distant visuals within one render pass. Never merge or remove world entities. */
public final class Optimizer {
    private static final SpatialIndex VISUALS = new SpatialIndex(4096);
    private static final SpatialIndex AUDIO = new SpatialIndex(256);
    private static boolean filterEntities, drops, items, carts, stands, projectiles, decorations;

    private Optimizer() {}
    public static void beginFrame() {
        // Check once per pass. A player using only frame caps or badges skips entity classification entirely.
        drops = SETTINGS.enabled(DROPS); items = SETTINGS.enabled(ITEMS); carts = SETTINGS.enabled(CARTS);
        stands = SETTINGS.enabled(STANDS); projectiles = SETTINGS.enabled(PROJECTILES); decorations = SETTINGS.enabled(DECOR);
        filterEntities = drops || items || carts || stands || projectiles || decorations;
        if (filterEntities) VISUALS.begin();
    }
    public static void beginTick() { AUDIO.begin(); }

    public static int stackCopies(ItemEntity item, int original) {
        if (original <= 2 || !SETTINGS.enabled(STACKS) || !item.isOnGround()) return original;
        var client = MinecraftClient.getInstance();
        var camera = client.gameRenderer.getCamera();
        if (!camera.isReady() || item.getWorld() != client.world) return original;
        double distance = item.squaredDistanceTo(camera.getPos());
        if (!(distance > 36) || !Double.isFinite(distance)) return original;
        var velocity = item.getVelocity();
        double speed = velocity.horizontalLengthSquared();
        if (speed > .0004 || Math.abs(velocity.y) > .12) return original;
        var stack = item.getStack();
        if (stack.isEmpty() || !StackData.plain(stack) || item.hasCustomName() || item.hasPassengers()
                || item.hasVehicle() || item.isOnFire() || item.isInvisible() || client.hasOutline(item)) return original;
        return BUDGET.stackCopies(original, distance, speed, velocity.y);
    }

    public static boolean skip(Entity e, double cameraX, double cameraY, double cameraZ) {
        if (!filterEntities) return false;
        var type = e.getType();
        boolean drop = (drops || items) && (e instanceof ItemEntity || e instanceof ExperienceOrbEntity);
        boolean decor = !drop && decorations && (type == EntityType.ITEM_FRAME || type == EntityType.GLOW_ITEM_FRAME || type == EntityType.PAINTING);
        boolean cart = !drop && carts && (e instanceof AbstractMinecartEntity || e instanceof TntEntity);
        if (!drop && !decor && !cart && !((stands || decorations) && e instanceof ArmorStandEntity)
                && !(projectiles && e instanceof ProjectileEntity)) return false;
        double distance = e.squaredDistanceTo(cameraX, cameraY, cameraZ);
        if (!(distance > 16) || !Double.isFinite(distance) || (drop && !drops && !BUDGET.skipItem(distance))
                || e.hasCustomName() || e.hasPassengers() || e.hasVehicle() || e.isOnFire()
                || e.isInvisible() || MinecraftClient.getInstance().hasOutline(e)) return false;

        Object kind = type;
        int precision = 2, variant = 0;
        if (decor) return BUDGET.skipDecor(distance);
        if (drop) {
            if (e instanceof ItemEntity item) {
                var stack = item.getStack();
                if (stack.isEmpty() || !StackData.plain(stack)) return false;
                kind = stack.getItem();
            } else if (e instanceof ExperienceOrbEntity orb) variant = orb.getOrbSize();
            if (BUDGET.skipItem(distance)) return true;
            var motion = e.getVelocity();
            if (!drops || !e.isOnGround() || !(motion.horizontalLengthSquared() <= 0.0004)
                    || !(Math.abs(motion.y) <= 0.12)) return false;
            precision = BUDGET.tier() == 0 ? 2 : 1;
        } else if (cart) {
            if (e.getVelocity().lengthSquared() > 0.0025) return false;
            if (e instanceof AbstractMinecartEntity minecart && minecart.hasCustomBlock()) return false;
            if (e instanceof TntMinecartEntity explosive) variant = explosive.getFuseTicks();
            if (e instanceof TntEntity tnt) variant = tnt.getFuse();
            precision = 4;
        } else if (e instanceof ArmorStandEntity armor) {
            if (armor.isMarker() || !empty(armor)) return false;
            if (BUDGET.skipDecor(distance)) return true;
            if (!stands) return false;
            precision = 8;
            variant = (armor.isSmall() ? 1 : 0) | (armor.shouldShowArms() ? 2 : 0)
                    | (Math.floorMod(Math.round(armor.getYaw() / 5.0f), 72) << 2);
        } else if (e instanceof ProjectileEntity) {
            if (distance < 64) return false;
            if (type != EntityType.ARROW && type != EntityType.SPECTRAL_ARROW) {
                var id = EntityType.getId(type);
                if (!id.getNamespace().equals("minecraft") || !id.getPath().equals("wind_charge")) return false;
            }
            // A different trajectory stays visible even if it crosses the same position.
            var v = e.getVelocity();
            int x = MathHelper.floor(v.x * 16), y = MathHelper.floor(v.y * 16), z = MathHelper.floor(v.z * 16);
            if (x < -512 || x > 511 || y < -512 || y > 511 || z < -512 || z > 511) return false;
            variant = (x + 512) << 20 | (y + 512) << 10 | (z + 512);
            precision = 8;
        } else return false;
        boolean duplicate = VISUALS.duplicate(kind, variant, MathHelper.floor(e.getX() * precision),
                MathHelper.floor(e.getY() * precision), MathHelper.floor(e.getZ() * precision), e.getId());
        if (drop && duplicate) BUDGET.duplicateDrop();
        return duplicate;
    }

    private static boolean empty(ArmorStandEntity armor) {
        return armor.getMainHandStack().isEmpty() && armor.getOffHandStack().isEmpty()
                && armor.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
                && armor.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
                && armor.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
                && armor.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    public static boolean skipSound(SoundInstance sound) {
        var client = MinecraftClient.getInstance();
        if (!client.isOnThread() || !SETTINGS.enabled(SOUNDS) || client.world == null) return false;
        SoundCategory category = sound.getCategory();
        if (category != SoundCategory.BLOCKS && category != SoundCategory.WEATHER && category != SoundCategory.AMBIENT) return false;
        if (sound.isRelative() || sound.isRepeatable() || sound instanceof TickableSoundInstance) return false;
        var id = sound.getId();
        if (!id.getNamespace().equals("minecraft")) return false;
        // Before sound set resolution, getPitch()/getVolume() can dereference a missing sound.
        return AUDIO.repeatedSound(id, category.ordinal(), MathHelper.floor(sound.getX()),
                MathHelper.floor(sound.getY()), MathHelper.floor(sound.getZ()));
    }
}
