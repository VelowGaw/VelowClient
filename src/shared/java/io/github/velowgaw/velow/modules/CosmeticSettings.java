package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

/** One local cape override. An absent selection leaves cape rendering to Vanilla. */
public final class CosmeticSettings {
    private Item cape;
    /** Compatibility for callers migrating from accessory settings; capes use Vanilla motion. */
    public boolean reducedMotion() { return false; }
    public void reducedMotion(boolean ignored) {}
    public Item selected(Slot slot) { Objects.requireNonNull(slot);return cape; }
    public boolean select(Slot slot,String id) {
        Item item=CosmeticCatalog.find(Objects.requireNonNull(slot),id);
        if(item==null)return false;
        cape=item;return true;
    }
    /** Resolve through the bundled catalog; callers cannot inject another texture path. */
    public boolean select(Item item) { return item!=null && select(item.slot(),item.id()); }
    public void clear(Slot slot) { Objects.requireNonNull(slot);cape=null; }
    public boolean anySelected() { return cape!=null; }
    public void load(Properties properties) {
        Objects.requireNonNull(properties);cape=null;
        String saved=properties.getProperty("LOCAL_CAPE");
        if(saved!=null)select(Slot.CAPE,saved.toLowerCase(Locale.ROOT));
    }
    public void store(Properties properties) {
        Objects.requireNonNull(properties);
        for(String legacy:new String[]{"LOCAL_HEAD","LOCAL_BACK","LOCAL_WINGS","COSMETIC_REDUCED_MOTION"})
            properties.remove(legacy);
        // Preserve the original LOCAL_CAPE enum contract, including VANILLA for no override.
        properties.setProperty("LOCAL_CAPE",cape==null?"VANILLA":cape.id().toUpperCase(Locale.ROOT));
    }
}
