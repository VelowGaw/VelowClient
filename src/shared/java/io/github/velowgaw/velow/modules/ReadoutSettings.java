package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.Modules.Feature;
import java.util.Properties;

/** The text panels share basic appearance controls. Their optional extra data stays panel-local. */
public final class ReadoutSettings {
    public enum Order { MODULE, ALPHABETICAL, WIDTH }
    private final Feature feature;
    private int rgb,opacity;
    private boolean background,theme,average,minimum,dynamic,angle,address,packNames,twelveHour,date;
    private Order order;
    private int revision;

    ReadoutSettings(Feature feature){this.feature=feature;reset();}
    public int revision(){return revision;}
    public boolean background(){return background;}
    public int opacity(){return opacity;}
    public boolean theme(){return theme;}
    public int rgb(){return rgb;}
    public boolean average(){return average;}
    public boolean minimum(){return minimum;}
    public boolean dynamic(){return dynamic;}
    public boolean angle(){return angle;}
    public boolean address(){return address;}
    public boolean packNames(){return packNames;}
    public boolean twelveHour(){return twelveHour;}
    public boolean date(){return date;}
    public Order order(){return order;}
    public void toggleBackground(){background=!background;}
    public void opacity(int n){opacity=(Math.max(0,Math.min(255,n))+2)/5*5;}
    public void toggleTheme(){theme=!theme;dynamic=false;}
    public void rgb(int value){rgb=value&0xffffff;theme=dynamic=false;}
    public void toggleDynamic(){dynamic=!dynamic;}
    /** Theme, custom RGB and FPS thresholds are mutually exclusive visible color modes. */
    public void nextColorMode(){
        if(dynamic){dynamic=false;theme=true;}
        else if(theme)theme=false;
        else dynamic=true;
    }
    public void toggleAverage(){average=!average;revision++;}
    public void toggleMinimum(){minimum=!minimum;revision++;}
    public void toggleAngle(){angle=!angle;revision++;}
    public void toggleAddress(){address=!address;revision++;}
    public void togglePackNames(){packNames=!packNames;revision++;}
    public void toggleTwelveHour(){twelveHour=!twelveHour;revision++;}
    public void toggleDate(){date=!date;revision++;}
    public void nextOrder(){order=switch(order){case MODULE->Order.ALPHABETICAL;case ALPHABETICAL->Order.WIDTH;case WIDTH->Order.MODULE;};revision++;}
    public int ink(int themeText,int fps){
        if(feature==Feature.FPS && dynamic && fps>0)return fps>=60?0xff95e5ad:fps>=30?0xffffcf80:0xffff9393;
        return theme?themeText:0xff000000|rgb;
    }
    public void reset(){
        background=theme=true;opacity=210;rgb=0xffffff;
        average=minimum=dynamic=angle=address=packNames=twelveHour=date=false;
        order=Order.MODULE;revision++;
    }
    void load(Properties p){
        reset();String key=feature.name()+".";
        background=!"false".equals(p.getProperty(key+"bg"));opacity(Modules.integer(p,key+"alpha",210));
        theme=!"false".equals(p.getProperty(key+"theme"));rgb=Modules.integer(p,key+"rgb",0xffffff)&0xffffff;
        switch(feature){
            case FPS->{average="true".equals(p.getProperty("FPS.mean"));minimum="true".equals(p.getProperty("FPS.min"));dynamic="true".equals(p.getProperty("FPS.dynamic"));}
            case DIRECTION->angle="true".equals(p.getProperty("DIRECTION.angle"));
            case SERVER->address="true".equals(p.getProperty("SERVER.address"));
            case PACKS->packNames="true".equals(p.getProperty("PACKS.names"));
            case CLOCK->{twelveHour="true".equals(p.getProperty("CLOCK.twelveHour"));date="true".equals(p.getProperty("CLOCK.date"));}
            case ACTIVE_MODULES->{try{order=Order.valueOf(p.getProperty("ACTIVE_MODULES.order","MODULE"));}catch(IllegalArgumentException ignored){order=Order.MODULE;}}
            default->{}
        }
    }
    void store(Properties p){
        String key=feature.name()+".";
        p.setProperty(key+"bg",""+background);p.setProperty(key+"alpha",""+opacity);
        p.setProperty(key+"theme",""+theme);p.setProperty(key+"rgb",""+rgb);
        switch(feature){
            case FPS->{p.setProperty("FPS.mean",""+average);p.setProperty("FPS.min",""+minimum);p.setProperty("FPS.dynamic",""+dynamic);}
            case DIRECTION->p.setProperty("DIRECTION.angle",""+angle);
            case SERVER->p.setProperty("SERVER.address",""+address);
            case PACKS->p.setProperty("PACKS.names",""+packNames);
            case CLOCK->{p.setProperty("CLOCK.twelveHour",""+twelveHour);p.setProperty("CLOCK.date",""+date);}
            case ACTIVE_MODULES->p.setProperty("ACTIVE_MODULES.order",order.name());
            default->{}
        }
    }
}
