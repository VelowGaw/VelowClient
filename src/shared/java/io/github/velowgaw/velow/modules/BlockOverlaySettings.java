package io.github.velowgaw.velow.modules;

import java.util.Properties;

/** Cosmetic color only. Vanilla owns selection, shape, reach and depth testing. */
public final class BlockOverlaySettings {
    public static final int DEFAULT_RGB=0xffffff, DEFAULT_OPACITY=102;
    private int rgb=DEFAULT_RGB,opacity=DEFAULT_OPACITY;
    public int rgb(){return rgb;}
    public void rgb(int value){rgb=value&0xffffff;}
    public int opacity(){return opacity;}
    public void opacity(int value){opacity=Math.max(0,Math.min(255,value));}
    public int argb(){return opacity<<24|rgb;}
    public float red(){return (rgb>>16&255)/255f;}
    public float green(){return (rgb>>8&255)/255f;}
    public float blue(){return (rgb&255)/255f;}
    public float alpha(){return opacity/255f;}
    /** Preserve Vanilla accessibility passes and any color supplied by another renderer. */
    public int color(int original,boolean eligible){return eligible && original==0x66000000?argb():original;}
    public void reset(){rgb=DEFAULT_RGB;opacity=DEFAULT_OPACITY;}
    /** Missing gameplay context leaves the original Vanilla rendering untouched. */
    public static boolean eligible(boolean enabled,boolean world,boolean player,boolean screen,
                                   boolean overlay,boolean hidden,boolean spectator){
        return enabled && world && player && !screen && !overlay && !hidden && !spectator;
    }
    void load(Properties p){
        rgb(Modules.integer(p,"BLOCK_OVERLAY_RGB",DEFAULT_RGB));
        opacity(Modules.integer(p,"BLOCK_OVERLAY_OPACITY",DEFAULT_OPACITY));
    }
    void store(Properties p){
        p.setProperty("BLOCK_OVERLAY_RGB",Integer.toString(rgb));
        p.setProperty("BLOCK_OVERLAY_OPACITY",Integer.toString(opacity));
    }
}
