package io.github.velowgaw.velow.modules;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** The complete bundled local collection. IDs and atlas order are stable saved-data contracts. */
public final class CosmeticCatalog {
    public enum Slot { CAPE, HEAD, BACK, WINGS }
    public static final String PREVIEW_PATH="textures/cosmetics/preview.png";
    public static final int PREVIEW_CELL=16, PREVIEW_WIDTH=512, PREVIEW_HEIGHT=16;
    public record Item(String id,Slot slot,String english,String indonesian,String texturePath,
                       int previewIndex,List<CosmeticGeometry.Box> boxes) {
        public Item {
            Objects.requireNonNull(id);Objects.requireNonNull(slot);Objects.requireNonNull(english);
            Objects.requireNonNull(indonesian);Objects.requireNonNull(texturePath);boxes=List.copyOf(boxes);
            if(!id.matches("[a-z][a-z0-9_]{1,31}") || english.isBlank() || indonesian.isBlank()
                    || !texturePath.equals("textures/"+(slot==Slot.CAPE?"capes/":"cosmetics/")+id+".png")
                    || previewIndex<0 || previewIndex>=32 || (slot==Slot.CAPE)!=boxes.isEmpty())
                throw new IllegalArgumentException("Invalid local cosmetic definition");
        }
    }
    private static Item item(String id,Slot slot,String english,String indonesian,int previewIndex) {
        return new Item(id,slot,english,indonesian,"textures/"+(slot==Slot.CAPE?"capes/":"cosmetics/")+id+".png",
                previewIndex,CosmeticGeometry.boxes(id));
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
            item("circuit",Slot.CAPE,"Circuit","Sirkuit",9),
            item("crown",Slot.HEAD,"Crown","Mahkota",10),
            item("cat_ears",Slot.HEAD,"Cat Ears","Telinga Kucing",11),
            item("halo",Slot.HEAD,"Halo","Lingkar Cahaya",12),
            item("top_hat",Slot.HEAD,"Top Hat","Topi Tinggi",13),
            item("antennae",Slot.HEAD,"Antennae","Antena",14),
            item("crystal",Slot.HEAD,"Crystal Crest","Jambul Kristal",15),
            item("horns",Slot.HEAD,"Horns","Tanduk",16),
            item("headphones",Slot.HEAD,"Headphones","Headphone",17),
            item("explorer_pack",Slot.BACK,"Explorer Pack","Ransel Penjelajah",18),
            item("quiver",Slot.BACK,"Quiver","Tabung Panah",19),
            item("crossed_blades",Slot.BACK,"Crossed Blades","Pedang Silang",20),
            item("satchel",Slot.BACK,"Satchel","Tas Selempang",21),
            item("jetpack",Slot.BACK,"Jetpack","Ransel Roket",22),
            item("clockwork",Slot.BACK,"Clockwork","Roda Gigi",23),
            item("banner",Slot.BACK,"Banner","Panji",24),
            item("turtle_shell",Slot.BACK,"Turtle Shell","Tempurung Kura-kura",25),
            item("feather",Slot.WINGS,"Feather Wings","Sayap Bulu",26),
            item("dragon",Slot.WINGS,"Dragon Wings","Sayap Naga",27),
            item("butterfly",Slot.WINGS,"Butterfly Wings","Sayap Kupu-kupu",28),
            item("mechanical",Slot.WINGS,"Mechanical Wings","Sayap Mekanik",29),
            item("crystal_wings",Slot.WINGS,"Crystal Wings","Sayap Kristal",30),
            item("phoenix",Slot.WINGS,"Phoenix Wings","Sayap Feniks",31));
    private static final Map<String,Item> BY_ID;
    private static final Map<Slot,List<Item>> BY_SLOT;
    static {
        Map<String,Item> ids=new LinkedHashMap<>();Map<Slot,List<Item>> slots=new EnumMap<>(Slot.class);
        for(Item item:ALL)if(ids.put(item.id,item)!=null)throw new IllegalStateException("Duplicate cosmetic ID");
        for(Slot slot:Slot.values())slots.put(slot,ALL.stream().filter(item->item.slot==slot).toList());
        BY_ID=Map.copyOf(ids);BY_SLOT=Map.copyOf(slots);
    }
    private CosmeticCatalog() {}
    /** Cached immutable views; no model, list or identifier construction on selection reads. */
    public static List<Item> all() { return ALL; }
    public static List<Item> items(Slot slot) { return BY_SLOT.get(Objects.requireNonNull(slot)); }
    public static Item find(String id) { return id==null?null:BY_ID.get(id); }
    public static Item find(Slot slot,String id) {
        Objects.requireNonNull(slot);Item item=find(id);return item!=null && item.slot==slot?item:null;
    }
}
