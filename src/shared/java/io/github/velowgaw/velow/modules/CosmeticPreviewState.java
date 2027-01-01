package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** GUI-only render inputs. Never changes equipped cosmetics, player entities or saved preferences. */
public final class CosmeticPreviewState {
    private static final AtomicInteger IDS=new AtomicInteger(Integer.MIN_VALUE+1);
    private static int actorId;
    private static Map<Slot,Item> items=Map.of();
    private static boolean reduced;
    private static float age;
    private CosmeticPreviewState() {}
    public static int newActorId() { return IDS.getAndIncrement(); }
    public static void register(int id,Map<Slot,String> choices,boolean reducedMotion,float ageInTicks) {
        if(id>=0 || !Float.isFinite(ageInTicks))throw new IllegalArgumentException("Invalid wardrobe render input");
        boolean changed=false;
        for(var slot:Slot.values())if(items.get(slot)!=CosmeticCatalog.find(slot,choices.get(slot)))changed=true;
        if(changed){
            var selected=new EnumMap<Slot,Item>(Slot.class);
            for(var slot:Slot.values()){
                Item item=CosmeticCatalog.find(slot,choices.get(slot));
                if(item!=null)selected.put(slot,item);
            }
            items=Map.copyOf(selected);
        }
        actorId=id;reduced=reducedMotion;age=ageInTicks;
    }
    public static boolean matches(int id) { return actorId!=0 && actorId==id; }
    public static Item selected(Slot slot) { return items.get(slot); }
    public static boolean reducedMotion() { return reduced; }
    public static float age() { return age; }
    public static void clear(int id) {
        if(matches(id)){actorId=0;items=Map.of();age=0;reduced=false;}
    }
}
