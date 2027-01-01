package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

/** Four independent local-only choices; an absent choice leaves that slot to Vanilla. */
public final class CosmeticSettings {
    private final EnumMap<Slot,Item> selected=new EnumMap<>(Slot.class);
    private boolean reducedMotion;
    public boolean reducedMotion() { return reducedMotion; }
    public void reducedMotion(boolean value) { reducedMotion=value; }
    public Item selected(Slot slot) { return selected.get(Objects.requireNonNull(slot)); }
    public boolean select(Slot slot,String id) {
        Item item=CosmeticCatalog.find(Objects.requireNonNull(slot),id);
        if(item==null)return false;
        selected.put(slot,item);return true;
    }
    /** Resolve through the catalog so an external caller cannot inject arbitrary geometry or paths. */
    public boolean select(Item item) { return item!=null && select(item.slot(),item.id()); }
    public void clear(Slot slot) { selected.remove(Objects.requireNonNull(slot)); }
    public boolean anySelected() { return !selected.isEmpty(); }
    public void load(Properties properties) {
        Objects.requireNonNull(properties);selected.clear();
        reducedMotion=Boolean.parseBoolean(properties.getProperty("COSMETIC_REDUCED_MOTION","false"));
        for(Slot slot:Slot.values()) {
            String saved=properties.getProperty("LOCAL_"+slot.name());
            if(saved!=null)select(slot,saved.toLowerCase(Locale.ROOT));
        }
    }
    public void store(Properties properties) {
        Objects.requireNonNull(properties);
        properties.setProperty("COSMETIC_REDUCED_MOTION",Boolean.toString(reducedMotion));
        for(Slot slot:Slot.values()) {
            Item item=selected(slot);
            // Retain the 1.6/previous 2.0 LOCAL_CAPE enum contract, including VANILLA for no override.
            String value=item==null?(slot==Slot.CAPE?"VANILLA":"NONE"):
                    slot==Slot.CAPE?item.id().toUpperCase(Locale.ROOT):item.id();
            properties.setProperty("LOCAL_"+slot.name(),value);
        }
    }
}
