package io.github.velowgaw.velow.modules;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Bundled cape collection. IDs and atlas positions preserve saved 1.6 preferences. */
public final class CosmeticCatalog {
    public enum Slot { CAPE }
    public static final String PREVIEW_PATH="textures/cosmetics/preview.png";
    // Preserve the atlas dimensions for existing wardrobe and resource consumers.
    public static final int PREVIEW_CELL=16, PREVIEW_WIDTH=512, PREVIEW_HEIGHT=16;
    public record Item(String id,Slot slot,String english,String indonesian,String texturePath,int previewIndex) {
        public Item {
            Objects.requireNonNull(id);Objects.requireNonNull(slot);Objects.requireNonNull(english);
            Objects.requireNonNull(indonesian);Objects.requireNonNull(texturePath);
            if(!id.matches("[a-z][a-z0-9_]{1,31}") || english.isBlank() || indonesian.isBlank()
                    || !texturePath.equals("textures/capes/"+id+".png") || previewIndex<0 || previewIndex>=10)
                throw new IllegalArgumentException("Invalid local cape definition");
        }
    }
    private static Item item(String id,Slot slot,String english,String indonesian,int previewIndex) {
        return new Item(id,slot,english,indonesian,"textures/capes/"+id+".png",previewIndex);
    }
    private static final List<Item> ALL=List.of(
            item("velocity",Slot.CAPE,"Velocity","Velocity",0),
            item("aurora",Slot.CAPE,"Aurora","Aurora",1),
            item("ember",Slot.CAPE,"Ember","Bara",2),
            item("lunar",Slot.CAPE,"Lunar","Rembulan",3),
            item("tidal",Slot.CAPE,"Tidal","Pasang",4),
            item("verdant",Slot.CAPE,"Verdant","Rimbun",5),
            item("solar",Slot.CAPE,"Solar","Surya",6),
            item("prism",Slot.CAPE,"Prism","Prisma",7),
            item("glacier",Slot.CAPE,"Glacier","Gletser",8),
            item("circuit",Slot.CAPE,"Circuit","Sirkuit",9));
    private static final Map<String,Item> BY_ID;
    static {
        Map<String,Item> ids=new LinkedHashMap<>();
        for(Item item:ALL)if(ids.put(item.id,item)!=null)throw new IllegalStateException("Duplicate cape ID");
        BY_ID=Map.copyOf(ids);
    }
    private CosmeticCatalog() {}
    /** Cached immutable views; no assets or temporary collections on selection reads. */
    public static List<Item> all() { return ALL; }
    public static List<Item> items(Slot slot) { Objects.requireNonNull(slot);return ALL; }
    public static Item find(String id) { return id==null?null:BY_ID.get(id); }
    public static Item find(Slot slot,String id) { Objects.requireNonNull(slot);return find(id); }
}
