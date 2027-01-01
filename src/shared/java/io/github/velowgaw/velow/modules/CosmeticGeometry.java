package io.github.velowgaw.velow.modules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Original bounded models, baked once in model pixels; renderers cache their engine model parts. */
public final class CosmeticGeometry {
    public enum Part { FIXED, LEFT_WING, RIGHT_WING, LEFT_TIP, RIGHT_TIP, MOVING, MOVING_TIP }
    /** HEAD uses the head origin; BACK uses the body origin. Positive Z points behind the player.
     * Wing boxes are relative to pivots (+/-2,2,3) on the body, rather than the body origin; outer wing boxes use a second hinge six pixels from that pivot. */
    public record Box(float x,float y,float z,float width,float height,float depth,
                      int textureU,int textureV,Part part) {
        public Box {
            Objects.requireNonNull(part);
            if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)
                    || !Float.isFinite(width) || !Float.isFinite(height) || !Float.isFinite(depth)
                    || width<=0 || height<=0 || depth<=0 || width>16 || height>16 || depth>16
                    || x < -24 || y < -24 || z < -24 || x+width>24 || y+height>24 || z+depth>24
                    || textureU<0 || textureV<0 || textureU+2*(width+depth)>64 || textureV+height+depth>64)
                throw new IllegalArgumentException("Unbounded cosmetic box");
        }
    }
    private static final Map<String,List<Box>> MODELS = create();
    private CosmeticGeometry() {}
    public static List<Box> boxes(String id) { return MODELS.getOrDefault(id,List.of()); }
    private static Box b(int x,int y,int z,int w,int h,int d) {
        return new Box(x,y,z,w,h,d,0,0,Part.FIXED);
    }
    private static Box moving(Box box) { return part(box,Part.MOVING); }
    private static Box tip(Box box) { return part(box,Part.MOVING_TIP); }
    private static Box part(Box box,Part part) {
        return new Box(box.x,box.y,box.z,box.width,box.height,box.depth,box.textureU,box.textureV,part);
    }
    /** Decorative hinges are local to the same head/body anchor as their rigid supports. */
    public static float movingY(String id) {
        return switch(id) { case "antennae" -> -12; case "crystal" -> -10; case "jetpack" -> 10;
            case "clockwork" -> 6; case "banner" -> -1; default -> 0; };
    }
    public static float movingZ(String id) {
        return switch(id) { case "jetpack" -> 4; case "clockwork","banner" -> 3; default -> 0; };
    }
    public static float movingTipY(String id) { return id.equals("banner")?5:0; }
    private static void define(Map<String,List<Box>> models,String id,Box... boxes) {
        if (boxes.length==0 || boxes.length>32 || models.put(id,List.of(boxes))!=null)
            throw new IllegalStateException("Invalid cosmetic model: "+id);
    }
    private static void wings(Map<String,List<Box>> models,String id,Box... boxes) {
        List<Box> pair = new ArrayList<>(boxes.length*2);
        for(Box b:boxes) {
            boolean outer=b.x>=6;float hinge=outer?6:0;
            pair.add(new Box(b.x-hinge,b.y,b.z,b.width,b.height,b.depth,0,0,outer?Part.LEFT_TIP:Part.LEFT_WING));
            pair.add(new Box(-b.x-b.width+hinge,b.y,b.z,b.width,b.height,b.depth,0,0,outer?Part.RIGHT_TIP:Part.RIGHT_WING));
        }
        if (pair.size()>32 || models.put(id,List.copyOf(pair))!=null)
            throw new IllegalStateException("Invalid wing model: "+id);
    }
    private static Map<String,List<Box>> create() {
        Map<String,List<Box>> models = new LinkedHashMap<>();
        define(models,"crown",
                b(-5,-9,-5,10,2,1), b(-5,-9,4,10,2,1), b(-5,-9,-4,1,2,8), b(4,-9,-4,1,2,8),
                b(-5,-12,-5,2,3,1), b(-1,-13,-5,2,4,1), b(3,-12,-5,2,3,1),
                b(-5,-12,4,2,3,1), b(3,-12,4,2,3,1));
        define(models,"cat_ears",
                b(-5,-10,-2,3,3,3), b(-5,-12,-1,2,2,2), b(2,-10,-2,3,3,3), b(3,-12,-1,2,2,2));
        define(models,"halo",
                b(-5,-12,-5,10,1,1), b(-5,-12,4,10,1,1), b(-5,-12,-4,1,1,8), b(4,-12,-4,1,1,8));
        define(models,"top_hat",
                b(-6,-9,-6,12,1,12), b(-4,-14,-4,8,5,8), b(-4,-11,-4,8,1,8));
        define(models,"antennae",
                b(-4,-12,-1,1,4,1), b(3,-12,-1,1,4,1), moving(b(-5,-14,-2,3,2,3)), moving(b(2,-14,-2,3,2,3)));
        define(models,"crystal",
                b(-3,-10,-3,6,2,6), moving(b(-2,-13,-2,4,3,4)), moving(b(-1,-15,-1,2,2,2)));
        define(models,"horns",
                b(-6,-9,-2,2,3,3), b(-7,-12,-2,2,3,2), b(-6,-14,-2,1,2,2),
                b(4,-9,-2,2,3,3), b(5,-12,-2,2,3,2), b(5,-14,-2,1,2,2));
        define(models,"headphones",
                b(-5,-9,-2,10,1,3), b(-5,-8,-2,1,5,3), b(4,-8,-2,1,5,3),
                b(-6,-6,-3,2,4,5), b(4,-6,-3,2,4,5));
        define(models,"explorer_pack",
                b(-4,2,2,8,9,4), b(-4,1,2,8,2,5), b(-3,5,6,6,4,1),
                b(-5,4,2,1,5,3), b(4,4,2,1,5,3), b(-3,1,1,1,10,1), b(2,1,1,1,10,1));
        define(models,"quiver",
                b(1,1,2,4,11,4), b(0,1,2,6,2,5), b(1,-3,3,1,5,1), b(3,-4,4,1,6,1),
                b(0,-4,2,3,1,3), b(2,-5,3,3,1,3));
        define(models,"crossed_blades",
                b(-6,0,3,3,3,1), b(-4,2,3,3,3,1), b(-2,4,3,4,4,1), b(1,7,3,3,3,1), b(3,9,3,3,3,1),
                b(3,0,4,3,3,1), b(1,2,4,3,3,1), b(-2,4,4,4,4,1), b(-4,7,4,3,3,1), b(-6,9,4,3,3,1),
                b(-6,9,2,5,1,3), b(1,9,3,5,1,3));
        define(models,"satchel",
                b(-5,5,2,7,6,4), b(-5,4,2,7,2,5), b(-3,6,6,3,2,1),
                b(3,0,2,1,3,1), b(1,2,2,2,2,1), b(-1,3,2,2,2,1), b(-3,4,2,2,2,1));
        define(models,"jetpack",
                b(-4,2,2,3,8,4), b(1,2,2,3,8,4), b(-1,3,2,2,5,3),
                b(-4,1,3,3,1,2), b(1,1,3,3,1,2), moving(b(-3,10,3,1,3,2)), moving(b(2,10,3,1,3,2)));
        define(models,"clockwork",
                moving(b(-4,2,2,8,2,3)), moving(b(-4,8,2,8,2,3)), moving(b(-4,4,2,2,4,3)), moving(b(2,4,2,2,4,3)),
                moving(b(-1,0,2,2,2,3)), moving(b(-1,10,2,2,2,3)), moving(b(-6,5,2,2,2,3)), moving(b(4,5,2,2,2,3)),
                b(-1,4,4,2,4,2), b(-2,5,4,4,2,2));
        define(models,"banner",
                b(-5,-2,3,10,1,1), b(-1,-2,2,1,15,1), moving(b(-4,-1,3,8,5,1)), tip(b(-4,4,3,8,5,1)), tip(b(-3,9,3,6,2,1)), tip(b(-2,11,3,4,1,1)));
        define(models,"turtle_shell",
                b(-4,2,2,8,8,2), b(-3,3,4,6,6,2), b(-2,4,6,4,4,1),
                b(-5,3,2,1,6,1), b(4,3,2,1,6,1), b(-3,1,2,6,1,1), b(-3,10,2,6,1,1));
        wings(models,"feather",
                b(0,-2,0,3,9,2), b(3,-4,0,3,10,1), b(6,-5,0,2,10,1), b(8,-4,0,2,10,1),
                b(10,-2,0,2,9,1), b(3,6,0,2,5,1), b(6,5,0,2,5,1), b(9,6,0,2,3,1));
        wings(models,"dragon",
                b(0,0,0,4,2,2), b(3,-3,0,3,2,2), b(5,-6,0,3,2,2), b(7,-8,0,2,3,2),
                b(4,-2,0,6,4,1), b(5,2,0,7,3,1), b(4,5,0,6,3,1), b(3,8,0,3,2,1), b(10,0,0,2,4,1));
        wings(models,"butterfly",
                b(0,-1,0,3,6,1), b(3,-5,0,4,8,1), b(7,-6,0,4,8,1), b(11,-4,0,2,4,1),
                b(2,5,0,4,6,1), b(6,6,0,4,4,1), b(4,11,0,2,1,1));
        wings(models,"mechanical",
                b(0,0,0,3,3,3), b(3,-1,0,4,2,2), b(7,-3,0,5,2,2),
                b(4,2,0,3,5,1), b(8,0,0,3,7,1), b(12,-2,0,2,7,1), b(6,7,0,2,3,1));
        wings(models,"crystal_wings",
                b(0,0,0,3,4,2), b(3,-3,0,2,9,2), b(5,-6,0,2,12,1), b(7,-4,0,2,8,1),
                b(9,-2,0,2,5,1), b(3,6,0,2,5,1), b(5,7,0,2,2,1));
        wings(models,"phoenix",
                b(0,0,0,4,5,2), b(3,-3,0,3,8,1), b(6,-6,0,2,10,1), b(8,-9,0,2,11,1),
                b(10,-12,0,2,12,1), b(3,5,0,2,7,1), b(5,5,0,2,5,1), b(7,4,0,2,4,1));
        return Map.copyOf(models);
    }
}
