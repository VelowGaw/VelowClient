package io.github.velowgaw.velow.modules;

import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

/** Independently generated, bounded half-GUI-pixel geometry. No game or rendering dependencies. */
public final class CrosshairSettings {
    public enum Style {
        CROSS, DOT, CIRCLE, SQUARE;
        public String key() { return name().toLowerCase(Locale.ROOT); }
    }
    private Style style=Style.CROSS;
    private int size=6,halfThickness=2,gap=2,rgb=0xffffff;
    private Geometry geometry;

    public Style style() { return style; }
    public void style(Style value) {
        if(value==null)value=Style.CROSS;
        if(style!=value){style=value;geometry=null;}
    }
    public void nextStyle() {
        style(switch(style){case CROSS->Style.DOT;case DOT->Style.CIRCLE;case CIRCLE->Style.SQUARE;case SQUARE->Style.CROSS;});
    }
    /** Cross arm length; outer radius/half-width for the remaining shapes, in GUI pixels. */
    public int size() { return size; }
    public void size(int value) { int n=bound(value,1,30);if(size!=n){size=n;geometry=null;} }
    public double thickness() { return halfThickness/2.0; }
    public void thickness(double value) {
        int n=Double.isFinite(value)?(int)Math.round(Math.max(.5,Math.min(10,value))*2):2;
        if(halfThickness!=n){halfThickness=n;geometry=null;}
    }
    public int gap() { return gap; }
    public void gap(int value) { int n=bound(value,0,15);if(gap!=n){gap=n;geometry=null;} }
    public int rgb() { return rgb; }
    public void rgb(int value) { rgb=value&0xffffff; }
    public int channel(int shift) { checkShift(shift);return rgb>>shift&255; }
    public void channel(int shift,int value) {
        checkShift(shift);rgb=(rgb&~(255<<shift))|bound(value,0,255)<<shift;
    }
    private static void checkShift(int shift) { if(shift!=0 && shift!=8 && shift!=16)throw new IllegalArgumentException("RGB channel"); }
    public void reset() { style=Style.CROSS;size=6;halfThickness=2;gap=2;rgb=0xffffff;geometry=null; }
    public Geometry geometry() {
        if(geometry==null)geometry=Geometry.of(style,size,halfThickness,gap);
        return geometry;
    }
    void load(Properties p) {
        try { style(Style.valueOf(p.getProperty("CROSSHAIR_STYLE","CROSS").toUpperCase(Locale.ROOT))); }
        catch(IllegalArgumentException ignored) { style(Style.CROSS); }
        size(number(p,"CROSSHAIR_SIZE",6));gap(number(p,"CROSSHAIR_GAP",2));
        try { thickness(Double.parseDouble(p.getProperty("CROSSHAIR_THICKNESS","1"))); }
        catch(NumberFormatException ignored) { thickness(1); }
        channel(16,number(p,"CROSSHAIR_RED",255));channel(8,number(p,"CROSSHAIR_GREEN",255));channel(0,number(p,"CROSSHAIR_BLUE",255));
    }
    void store(Properties p) {
        p.setProperty("CROSSHAIR_STYLE",style.name());p.setProperty("CROSSHAIR_SIZE",""+size);
        p.setProperty("CROSSHAIR_THICKNESS",""+thickness());p.setProperty("CROSSHAIR_GAP",""+gap);
        p.setProperty("CROSSHAIR_RED",""+channel(16));p.setProperty("CROSSHAIR_GREEN",""+channel(8));p.setProperty("CROSSHAIR_BLUE",""+channel(0));
    }
    private static int number(Properties p,String key,int fallback) {
        try { return Integer.parseInt(p.getProperty(key,"")); }catch(NumberFormatException ignored){return fallback;}
    }
    private static int bound(int value,int min,int max) { return Math.max(min,Math.min(max,value)); }

    /** Immutable rectangle list; coordinates and dimensions are half GUI pixels. */
    public static final class Geometry {
        private final int[] rectangles;
        private Geometry(int[] values,int length) { rectangles=Arrays.copyOf(values,length); }
        public int count() { return rectangles.length/4; }
        public int x(int i) { return rectangles[i*4]; }
        public int y(int i) { return rectangles[i*4+1]; }
        public int width(int i) { return rectangles[i*4+2]; }
        public int height(int i) { return rectangles[i*4+3]; }
        private static Geometry of(Style style,int size,int thickness,int gap) {
            var b=new Builder();int radius=size*2,space=gap*2,low=-thickness/2;
            if(style==Style.CROSS) {
                b.add(-space-radius,low,radius,thickness);b.add(space,low,radius,thickness);
                b.add(low,-space-radius,thickness,radius);b.add(low,space,thickness,radius);
            } else if(style==Style.SQUARE) {
                int inner=Math.max(0,radius-thickness);
                b.add(-radius,-radius,radius*2,radius-inner);b.add(-radius,inner,radius*2,radius-inner);
                b.add(-radius,-inner,radius-inner,inner*2);b.add(inner,-inner,radius-inner,inner*2);
            } else {
                int inner=style==Style.DOT?0:Math.max(0,radius-thickness);
                for(int y=-radius;y<radius;y++) {
                    double center=y+.5;
                    int outer=(int)Math.floor(Math.sqrt(radius*radius-center*center)+.5);
                    int hole=Math.abs(center)<inner?(int)Math.floor(Math.sqrt(inner*inner-center*center)+.5):0;
                    if(hole==0)b.add(-outer,y,outer*2,1);
                    else {b.add(-outer,y,outer-hole,1);b.add(hole,y,outer-hole,1);}
                }
            }
            return new Geometry(b.values,b.length);
        }
    }
    private static final class Builder {
        // At most 120 half-pixel rows, with two non-overlapping spans per row.
        private final int[] values=new int[240*4];
        private int length;
        void add(int x,int y,int w,int h) {
            if(w<=0 || h<=0)return;
            if(length>=4 && values[length-4]==x && values[length-2]==w && values[length-3]+values[length-1]==y) {
                values[length-1]+=h;return;
            }
            values[length++]=x;values[length++]=y;values[length++]=w;values[length++]=h;
        }
    }
}
