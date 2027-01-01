package io.github.velowgaw.velow.modules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Original volumetric accessories. Coordinates and dimensions are model pixels, not GUI scale. */
public final class CosmeticGeometry {
    public enum Part { FIXED, LEFT_WING, RIGHT_WING, LEFT_TIP, RIGHT_TIP, MOVING, MOVING_TIP }
    public enum Shape { BEVEL, ELLIPSOID, CYLINDER_Y, CYLINDER_X, CYLINDER_Z, RING_Y, RING_Z,
        GEM, EAR, HORN_LEFT, HORN_RIGHT, FEATHER_LEFT, FEATHER_RIGHT, BLADE_LEFT, BLADE_RIGHT }
    /** HEAD follows the head origin; BACK follows the torso. Positive Z points behind the player.
     * Wing coordinates are local to pivots (+/-2,2,3), with a second hinge six pixels out. */
    public record Box(float x,float y,float z,float width,float height,float depth,
                      int textureU,int textureV,Part part,Shape shape) {
        /** Retained for saved tooling/older model callers; new models use explicit solid shapes. */
        public Box(float x,float y,float z,float width,float height,float depth,int textureU,int textureV,Part part) {
            this(x,y,z,width,height,depth,textureU,textureV,part,Shape.BEVEL);
        }
        public Box {
            Objects.requireNonNull(part);Objects.requireNonNull(shape);
            if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)
                    || !Float.isFinite(width) || !Float.isFinite(height) || !Float.isFinite(depth)
                    || width<=0 || height<=0 || depth<=0 || width>16 || height>16 || depth>16
                    || x < -24 || y < -24 || z < -24 || x+width>24 || y+height>24 || z+depth>24
                    || textureU<0 || textureV<0 || textureU+2*(width+depth)>64 || textureV+height+depth>64)
                throw new IllegalArgumentException("Unbounded cosmetic solid");
        }
    }
    private static final Map<String,List<Box>> MODELS = create();
    private CosmeticGeometry() {}
    public static List<Box> boxes(String id) { return MODELS.getOrDefault(id,List.of()); }
    private static Box s(Shape shape,int x,int y,int z,int w,int h,int d) {
        return new Box(x,y,z,w,h,d,0,0,Part.FIXED,shape);
    }
    private static Box b(int x,int y,int z,int w,int h,int d) { return s(Shape.BEVEL,x,y,z,w,h,d); }
    private static Box e(int x,int y,int z,int w,int h,int d) { return s(Shape.ELLIPSOID,x,y,z,w,h,d); }
    private static Box cy(int x,int y,int z,int w,int h,int d) { return s(Shape.CYLINDER_Y,x,y,z,w,h,d); }
    private static Box cx(int x,int y,int z,int w,int h,int d) { return s(Shape.CYLINDER_X,x,y,z,w,h,d); }
    private static Box cz(int x,int y,int z,int w,int h,int d) { return s(Shape.CYLINDER_Z,x,y,z,w,h,d); }
    private static Box ry(int x,int y,int z,int w,int h,int d) { return s(Shape.RING_Y,x,y,z,w,h,d); }
    private static Box rz(int x,int y,int z,int w,int h,int d) { return s(Shape.RING_Z,x,y,z,w,h,d); }
    private static Box g(int x,int y,int z,int w,int h,int d) { return s(Shape.GEM,x,y,z,w,h,d); }
    private static Box ear(int x,int y,int z,int w,int h,int d) { return s(Shape.EAR,x,y,z,w,h,d); }
    private static Box hl(int x,int y,int z,int w,int h,int d) { return s(Shape.HORN_LEFT,x,y,z,w,h,d); }
    private static Box hr(int x,int y,int z,int w,int h,int d) { return s(Shape.HORN_RIGHT,x,y,z,w,h,d); }
    private static Box f(int x,int y,int z,int w,int h,int d) { return s(Shape.FEATHER_LEFT,x,y,z,w,h,d); }
    private static Box bl(int x,int y,int z,int w,int h,int d) { return s(Shape.BLADE_LEFT,x,y,z,w,h,d); }
    private static Box br(int x,int y,int z,int w,int h,int d) { return s(Shape.BLADE_RIGHT,x,y,z,w,h,d); }
    private static Box moving(Box box) { return part(box,Part.MOVING); }
    private static Box tip(Box box) { return part(box,Part.MOVING_TIP); }
    private static Box part(Box box,Part part) {
        return new Box(box.x,box.y,box.z,box.width,box.height,box.depth,box.textureU,box.textureV,part,box.shape);
    }
    public static float movingY(String id) {
        return switch(id) { case "antennae" -> -12; case "crystal" -> -10; case "jetpack" -> 10;
            case "clockwork" -> 6; case "banner" -> -1; default -> 0; };
    }
    public static float movingZ(String id) {
        return switch(id) { case "jetpack" -> 4; case "clockwork","banner" -> 3; default -> 0; };
    }
    public static float movingTipY(String id) { return id.equals("banner")?5:0; }
    private static void define(Map<String,List<Box>> models,String id,Box... boxes) {
        if(boxes.length==0 || boxes.length>32 || models.put(id,List.of(boxes))!=null)
            throw new IllegalStateException("Invalid cosmetic model: "+id);
    }
    private static Shape reflected(Shape shape) {
        return switch(shape) { case HORN_LEFT -> Shape.HORN_RIGHT; case HORN_RIGHT -> Shape.HORN_LEFT;
            case FEATHER_LEFT -> Shape.FEATHER_RIGHT; case FEATHER_RIGHT -> Shape.FEATHER_LEFT;
            case BLADE_LEFT -> Shape.BLADE_RIGHT; case BLADE_RIGHT -> Shape.BLADE_LEFT; default -> shape; };
    }
    private static void wings(Map<String,List<Box>> models,String id,Box... boxes) {
        List<Box> pair=new ArrayList<>(boxes.length*2);
        for(Box box:boxes) {
            boolean outer=box.x>=6;float hinge=outer?6:0;
            pair.add(new Box(box.x-hinge,box.y,box.z,box.width,box.height,box.depth,0,0,
                    outer?Part.LEFT_TIP:Part.LEFT_WING,box.shape));
            pair.add(new Box(-box.x-box.width+hinge,box.y,box.z,box.width,box.height,box.depth,0,0,
                    outer?Part.RIGHT_TIP:Part.RIGHT_WING,reflected(box.shape)));
        }
        if(pair.size()>32 || models.put(id,List.copyOf(pair))!=null)
            throw new IllegalStateException("Invalid wing model: "+id);
    }
    private static Map<String,List<Box>> create() {
        Map<String,List<Box>> models=new LinkedHashMap<>();
        define(models,"crown",
                ry(-6,-10,-6,12,2,12),g(-1,-15,-6,2,6,3),g(-5,-13,-4,2,4,3),g(3,-13,-4,2,4,3),
                g(-5,-13,2,2,4,3),g(3,-13,2,2,4,3),g(-1,-14,4,2,5,2));
        define(models,"cat_ears",
                ear(-6,-14,-2,5,7,4),ear(1,-14,-2,5,7,4),g(-5,-12,-3,3,4,2),g(2,-12,-3,3,4,2));
        define(models,"halo",ry(-7,-14,-7,14,2,14),ry(-5,-13,-5,10,1,10));
        define(models,"top_hat",cy(-7,-10,-7,14,2,14),cy(-5,-18,-5,10,9,10),ry(-6,-12,-6,12,2,12));
        define(models,"antennae",
                cy(-5,-13,-1,2,5,2),cy(3,-13,-1,2,5,2),moving(e(-7,-17,-3,6,5,6)),moving(e(1,-17,-3,6,5,6)));
        define(models,"crystal",
                ry(-4,-10,-4,8,2,8),moving(g(-3,-18,-3,6,9,6)),moving(g(-5,-14,-1,3,5,3)),moving(g(2,-14,-1,3,5,3)));
        define(models,"horns",hl(-10,-18,-3,7,11,6),hr(3,-18,-3,7,11,6),ry(-5,-9,-5,10,1,10));
        define(models,"headphones",
                ry(-6,-11,-5,12,3,10),b(-7,-9,-2,2,6,4),b(5,-9,-2,2,6,4),
                cx(-9,-7,-4,4,6,7),cx(5,-7,-4,4,6,7),cx(-10,-6,-2,2,4,3),cx(8,-6,-2,2,4,3));
        define(models,"explorer_pack",
                b(-5,1,2,10,11,6),b(-5,0,2,10,3,7),b(-4,6,7,8,5,3),
                cy(-7,3,3,3,7,4),cy(4,3,3,3,7,4),b(-4,1,1,2,11,2),b(2,1,1,2,11,2),b(-1,3,8,2,3,2));
        define(models,"quiver",
                cy(0,1,2,6,12,6),ry(-1,0,1,8,3,8),cy(0,-5,4,1,8,1),cy(3,-6,3,1,9,1),
                f(-1,-7,3,3,4,2),f(2,-8,2,3,4,2),b(0,9,3,6,2,6));
        define(models,"crossed_blades",
                bl(-8,-3,3,16,16,3),br(-8,-3,6,16,16,3),b(-8,9,2,6,2,5),b(2,9,5,6,2,5),
                cy(-7,10,3,2,5,3),cy(5,10,6,2,5,3));
        define(models,"satchel",
                b(-6,4,2,9,8,6),b(-6,3,2,9,3,7),cz(-3,6,8,3,3,2),
                b(3,0,2,2,4,2),b(1,2,2,3,3,2),b(-2,3,2,4,2,2),b(-4,4,2,3,2,2));
        define(models,"jetpack",
                cy(-6,1,2,5,11,6),cy(1,1,2,5,11,6),b(-2,3,3,4,6,4),
                e(-6,0,2,5,3,6),e(1,0,2,5,3,6),moving(g(-5,10,3,3,6,4)),moving(g(2,10,3,3,6,4)),b(-2,5,7,4,3,2));
        define(models,"clockwork",
                moving(rz(-6,0,3,12,12,4)),moving(b(-1,-2,3,2,3,4)),moving(b(-1,11,3,2,3,4)),
                moving(b(-8,5,3,3,2,4)),moving(b(5,5,3,3,2,4)),cz(-2,4,5,4,4,4),b(-1,3,7,2,4,2));
        define(models,"banner",
                cx(-6,-3,2,12,2,3),cy(-1,-3,2,2,16,2),moving(b(-5,-1,3,10,5,3)),
                tip(b(-5,4,3,10,5,3)),tip(g(-5,8,3,10,5,3)));
        define(models,"turtle_shell",
                e(-6,0,2,12,13,8),e(-4,2,7,8,9,4),b(-1,3,10,2,7,2),b(-4,6,9,8,2,2),
                b(-4,1,2,2,11,2),b(2,1,2,2,11,2));
        wings(models,"feather",
                e(0,-2,0,4,10,4),f(3,-5,0,4,13,4),f(6,-7,0,3,15,3),f(9,-6,0,3,15,3),
                f(12,-4,0,3,14,3),f(3,5,0,3,8,3),f(6,6,0,3,7,3),f(9,7,0,3,5,3));
        wings(models,"dragon",
                hl(0,-5,0,7,9,4),hl(6,-10,0,8,10,4),e(3,-3,0,7,9,3),e(8,-4,0,7,9,3),
                e(4,3,0,7,8,3),g(12,-8,0,4,5,4),g(8,7,0,3,6,3));
        wings(models,"butterfly",
                e(0,-2,0,4,9,4),e(3,-9,0,7,12,4),e(9,-10,0,7,12,4),
                e(3,3,0,6,10,4),e(8,4,0,6,8,4),g(11,-6,3,3,5,2));
        wings(models,"mechanical",
                cz(0,-1,0,4,5,5),b(3,-3,0,5,3,4),b(7,-6,0,7,3,4),
                bl(3,0,0,4,10,3),bl(7,-2,0,4,12,3),bl(11,-5,0,4,13,3),cy(5,8,0,2,5,3));
        wings(models,"crystal_wings",
                g(0,-1,0,4,7,5),g(3,-5,0,4,13,4),g(6,-9,0,3,16,4),g(9,-7,0,3,14,4),
                g(12,-4,0,3,11,4),g(3,6,0,3,7,4),g(6,7,0,3,5,4));
        wings(models,"phoenix",
                e(0,-2,0,4,10,5),f(3,-5,0,4,13,4),f(6,-9,0,3,16,4),f(9,-12,0,3,16,4),
                f(12,-15,0,3,16,4),f(3,5,0,3,10,4),f(6,5,0,3,8,4),f(9,4,0,3,7,4));
        return Map.copyOf(models);
    }
}
