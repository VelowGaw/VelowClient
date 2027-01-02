package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/** Detached GUI cape selection. Never writes equipped choices or saved preferences. */
public final class CosmeticPreviewState {
    private static final AtomicInteger IDS=new AtomicInteger(Integer.MIN_VALUE+1);
    private static int actorId;
    private static Item cape;
    private static float age;
    private CosmeticPreviewState() {}
    public static int newActorId() { return IDS.getAndIncrement(); }
    /** Legacy motion argument is ignored: the remaining cape follows Vanilla animation. */
    public static void register(int id,Map<Slot,String> choices,boolean ignoredReducedMotion,float ageInTicks) {
        if(id>=0 || !Float.isFinite(ageInTicks))throw new IllegalArgumentException("Invalid wardrobe render input");
        Objects.requireNonNull(choices);
        Item selected=CosmeticCatalog.find(Slot.CAPE,choices.get(Slot.CAPE));
        actorId=id;cape=selected;age=ageInTicks;
    }
    public static boolean matches(int id) { return actorId!=0 && actorId==id; }
    public static Item selected(Slot slot) { Objects.requireNonNull(slot);return cape; }
    public static boolean reducedMotion() { return false; }
    public static float age() { return age; }
    public static void clear(int id) {
        if(matches(id)){actorId=0;cape=null;age=0;}
    }
}
