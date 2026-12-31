package io.github.velowgaw.velow.modules;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;

/** Reuse immutable snapshots until their visible values change. No formatting during rendering. */
public final class Readouts {
    private static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("HH:mm:ss",Locale.ROOT);
    private static final DateTimeFormatter AM_PM=DateTimeFormatter.ofPattern("hh:mm:ss a",Locale.ENGLISH);
    private int current,mean,low;
    private String[] fps;
    private String meanLabel,minLabel;

    public int current(){return current;}
    public String[] fps(int value,int average,int minimum,String averageName,String minimumName){
        if(averageName==null)average=0;
        if(minimumName==null)minimum=0;
        if(fps!=null && value==current && average==mean && minimum==low
                && java.util.Objects.equals(averageName,meanLabel) && java.util.Objects.equals(minimumName,minLabel))return fps;
        current=value;mean=average;low=minimum;meanLabel=averageName;minLabel=minimumName;
        String[] data=new String[1+(meanLabel!=null?1:0)+(minLabel!=null?1:0)];
        data[0]=value+" FPS";
        if(meanLabel!=null)data[1]=meanLabel+"  "+(mean>0?Integer.toString(mean):"--");
        if(minLabel!=null)data[data.length-1]=minLabel+"  "+(low>0?Integer.toString(low):"--");
        return fps=data;
    }
    public static String[] clock(LocalDateTime time,ReadoutSettings options){
        String stamp=time.format(options.twelveHour()?AM_PM:CLOCK);
        return options.date()?new String[]{stamp,time.toLocalDate().toString()}:new String[]{stamp};
    }
    public static int yaw(float angle){
        int value=Math.round(angle%360);
        return value>=180?value-360:value< -180?value+360:value;
    }
    public static void sort(List<String> names,ReadoutSettings.Order order,ToIntFunction<String> width){
        if(order==ReadoutSettings.Order.ALPHABETICAL)names.sort(String.CASE_INSENSITIVE_ORDER);
        else if(order==ReadoutSettings.Order.WIDTH)names.sort(java.util.Comparator.comparingInt(width).reversed());
    }
    public static String[] server(String name,String address,boolean reveal,String fallback){
        String label=name==null || name.isBlank() || name.equalsIgnoreCase(address)?fallback:name;
        return reveal && address!=null && !address.isBlank()?new String[]{label,address}:new String[]{label};
    }
}
