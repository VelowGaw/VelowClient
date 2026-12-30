package io.github.velowgaw.velow.modules;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Properties;

/** Block coordinates, local labels and optional horizontal portal hints. No world lookups here. */
public final class CoordinateSettings {
    public enum Mode { COMPACT, DETAILED, MINIMAL }
    private Mode mode=Mode.COMPACT;
    private boolean dimension,direction,biome,portal,axes,background=true;
    private int opacity=210,rgb=0xffffff;
    private int lastX,lastY,lastZ;
    private long lastTargetX,lastTargetZ;
    private String world,facing,region;
    private String[] lines,parts;

    public Mode mode() { return mode; }
    public void nextMode() {
        mode=switch(mode){case COMPACT->Mode.DETAILED;case DETAILED->Mode.MINIMAL;case MINIMAL->Mode.COMPACT;};
        lines=null;
    }
    public boolean dimension(){return dimension;}
    public boolean direction(){return direction;}
    public boolean biome(){return biome;}
    public boolean portal(){return portal;}
    public boolean axes(){return axes;}
    public boolean background(){return background;}
    public int opacity(){return opacity;}
    public int rgb(){return rgb;}
    public void toggleDimension(){dimension=!dimension;lines=null;}
    public void toggleDirection(){direction=!direction;lines=null;}
    public void toggleBiome(){biome=!biome;lines=null;}
    public void togglePortal(){portal=!portal;lines=null;}
    public void toggleAxes(){axes=!axes;}
    public void toggleBackground(){background=!background;}
    public void opacity(int value){opacity=(Math.max(0,Math.min(255,value))+2)/5*5;}
    public void rgb(int value){rgb=value&0xffffff;}
    public void reset(){load(new Properties());}

    /** Only the two Vanilla dimensions have the known 8:1 ratio. Do not guess custom rules. */
    public String[] sample(double px,int y,double pz,String id,String heading,String biomeName) {
        int x=(int)Math.floor(px),z=(int)Math.floor(pz);
        double ratio=portal?switch(id){case "minecraft:overworld"->.125;case "minecraft:the_nether"->8;default->0;}:0;
        long tx=(long)Math.floor(px*ratio),tz=(long)Math.floor(pz*ratio);
        if(lines!=null && x==lastX && y==lastY && z==lastZ && tx==lastTargetX && tz==lastTargetZ
                && id.equals(world) && heading.equals(facing) && biomeName.equals(region))return lines;
        lastX=x;lastY=y;lastZ=z;lastTargetX=tx;lastTargetZ=tz;world=id;facing=heading;region=biomeName;
        var result=new ArrayList<String>(7);
        parts=switch(mode) {
            case COMPACT->new String[]{"XYZ "+x," / "+y," / "+z};
            case DETAILED->new String[]{"X  "+x,"Y  "+y,"Z  "+z};
            case MINIMAL->new String[]{""+x,"  "+y,"  "+z};
        };
        if(mode==Mode.DETAILED)java.util.Collections.addAll(result,parts);
        else result.add(parts[0]+parts[1]+parts[2]);
        if(dimension)result.add(switch(id){case "minecraft:overworld"->"Overworld";case "minecraft:the_nether"->"Nether";
            case "minecraft:the_end"->"The End";default->id;});
        if(direction)result.add(heading.toUpperCase(Locale.ROOT));
        if(biome)result.add(biomeName.replace('_',' '));
        if(ratio!=0)result.add((ratio<1?"Nether":"Overworld")+"  X "+tx+"  Z "+tz);
        lines=result.toArray(String[]::new);
        return lines;
    }
    public boolean split(String[] sample){return axes && mode!=Mode.DETAILED && lines==sample;}
    public String part(int axis){return parts[axis];}
    public int color(int index){
        if(axes && index>=0 && index<3)return switch(index){case 0->0xffff9393;case 1->0xff95e5ad;default->0xff91bcff;};
        return 0xff000000|rgb;
    }
    void load(Properties p){
        try{mode=Mode.valueOf(p.getProperty("COORD_MODE","COMPACT"));}catch(IllegalArgumentException invalid){mode=Mode.COMPACT;}
        dimension=Boolean.parseBoolean(p.getProperty("COORD_DIMENSION"));
        direction=Boolean.parseBoolean(p.getProperty("COORD_DIRECTION"));
        biome=Boolean.parseBoolean(p.getProperty("COORD_BIOME"));
        portal=Boolean.parseBoolean(p.getProperty("COORD_PORTAL"));
        axes=Boolean.parseBoolean(p.getProperty("COORD_AXES"));
        background=!"false".equals(p.getProperty("COORD_BACKGROUND"));
        opacity(Modules.integer(p,"COORD_OPACITY",210));rgb(Modules.integer(p,"COORD_RGB",0xffffff));
        lines=parts=null;
    }
    void store(Properties p){
        p.setProperty("COORD_MODE",mode.name());p.setProperty("COORD_DIMENSION",""+dimension);
        p.setProperty("COORD_DIRECTION",""+direction);p.setProperty("COORD_BIOME",""+biome);
        p.setProperty("COORD_PORTAL",""+portal);p.setProperty("COORD_AXES",""+axes);
        p.setProperty("COORD_BACKGROUND",""+background);p.setProperty("COORD_OPACITY",""+opacity);p.setProperty("COORD_RGB",""+rgb);
    }
}
