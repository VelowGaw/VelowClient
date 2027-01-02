package io.github.velowgaw.velow.modules;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;

/** Local-only points. Raw server addresses/save paths never enter the persisted schema. */
public final class Waypoints {
    public static final int MAX_POINTS=256, MAX_PER_CONTEXT=64, MAX_NAME=48, MAX_HUD=5;
    public static final long MAX_BYTES=262144;
    public static final double HORIZONTAL_LIMIT=30_000_000, VERTICAL_LIMIT=2048;
    public enum Kind { SERVER, SAVE }
    public record Context(String scope,String dimension) {
        public Context {
            if(scope==null || !scope.matches("[0-9a-f]{64}") || dimension==null
                    || dimension.length()>128 || !dimension.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))
                throw new IllegalArgumentException("Invalid waypoint context");
        }
        public static Context of(Kind kind,String identity,String dimension) {
            Objects.requireNonNull(kind);
            if(identity==null || identity.isBlank())throw new IllegalArgumentException("Missing world identity");
            String value=kind==Kind.SERVER?identity.strip().toLowerCase(Locale.ROOT):identity;
            try {
                byte[] digest=MessageDigest.getInstance("SHA-256").digest((kind.name()+"\n"+value).getBytes(StandardCharsets.UTF_8));
                return new Context(HexFormat.of().formatHex(digest),dimension);
            } catch(NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        }
    }
    public record Point(UUID id,String name,double x,double y,double z,boolean visible) {
        public Point {
            Objects.requireNonNull(id);name=cleanName(name);
            if(name.isBlank() || !coordinate(x,HORIZONTAL_LIMIT) || !coordinate(z,HORIZONTAL_LIMIT)
                    || !coordinate(y,VERTICAL_LIMIT))throw new IllegalArgumentException("Invalid waypoint");
        }
    }
    private final Map<Context,List<Point>> points=new LinkedHashMap<>();
    private int size,revision;
    public int size(){return size;}
    public int revision(){return revision;}
    /** Stable immutable snapshot, rebuilt only after editing this partition. */
    public List<Point> points(Context context){return context==null?List.of():points.getOrDefault(context,List.of());}
    public boolean canAdd(Context context){return context!=null && size<MAX_POINTS && points(context).size()<MAX_PER_CONTEXT;}
    public Point add(Context context,String name,double x,double y,double z){
        if(!canAdd(context))throw new IllegalStateException("Waypoint limit reached");
        Point point=new Point(UUID.randomUUID(),name,x,y,z,true);
        var copy=new ArrayList<>(points(context));copy.add(point);points.put(context,List.copyOf(copy));size++;revision++;
        return point;
    }
    public boolean rename(Context context,UUID id,String name){return replace(context,id,name,null);}
    public boolean visible(Context context,UUID id,boolean visible){return replace(context,id,null,visible);}
    private boolean replace(Context context,UUID id,String name,Boolean visible){
        var old=points(context);
        for(int i=0;i<old.size();i++)if(old.get(i).id().equals(id)){
            Point p=old.get(i),next=new Point(p.id(),name==null?p.name():name,p.x(),p.y(),p.z(),visible==null?p.visible():visible);
            if(p.equals(next))return true;
            var copy=new ArrayList<>(old);copy.set(i,next);points.put(context,List.copyOf(copy));revision++;return true;
        }
        return false;
    }
    public boolean remove(Context context,UUID id){
        var copy=new ArrayList<>(points(context));
        if(!copy.removeIf(p->p.id().equals(id)))return false;
        if(copy.isEmpty())points.remove(context);else points.put(context,List.copyOf(copy));size--;revision++;return true;
    }
    public static String cleanName(String text){
        if(text==null)return "";
        var out=new StringBuilder();
        text.codePoints().filter(c->!Character.isISOControl(c) && Character.getType(c)!=Character.FORMAT
                && c!=0x00a7 && c!=0x2028 && c!=0x2029).limit(MAX_NAME).forEach(out::appendCodePoint);
        return out.toString().strip();
    }
    private static boolean coordinate(double value,double limit){return Double.isFinite(value) && Math.abs(value)<=limit;}
    public static double parseCoordinate(String text){
        if(text==null || text.length()>32)throw new IllegalArgumentException("Invalid coordinate");
        double value=Double.parseDouble(text.strip());
        if(!coordinate(value,HORIZONTAL_LIMIT))throw new IllegalArgumentException("Invalid coordinate");
        return value;
    }
    public static Waypoints load(Path path) throws IOException {
        Waypoints result=new Waypoints();
        if(!Files.exists(path))return result;
        if(Files.size(path)>MAX_BYTES)throw new IOException("Waypoint file exceeds limit");
        Properties p=new Properties();
        try(var reader=Files.newBufferedReader(path)){p.load(reader);}
        catch(IllegalArgumentException invalid){throw new IOException("Malformed waypoint file",invalid);}
        if(!"1".equals(p.getProperty("schema")))throw new IOException("Unsupported waypoint schema");
        try {
            int count=Integer.parseInt(p.getProperty("count","-1"));
            if(count<0 || count>MAX_POINTS)throw new IllegalArgumentException("Invalid point count");
            for(int i=0;i<count;i++){
                String k="point."+i+".";
                Context context=new Context(p.getProperty(k+"scope"),p.getProperty(k+"dimension"));
                String shown=p.getProperty(k+"visible");
                if(!"true".equals(shown) && !"false".equals(shown))throw new IllegalArgumentException("Invalid visibility");
                Point point=new Point(UUID.fromString(p.getProperty(k+"id")),p.getProperty(k+"name"),
                        parseCoordinate(p.getProperty(k+"x")),parseCoordinate(p.getProperty(k+"y")),parseCoordinate(p.getProperty(k+"z")),Boolean.parseBoolean(shown));
                if(!result.canAdd(context) || result.points(context).stream().anyMatch(v->v.id().equals(point.id())))
                    throw new IllegalArgumentException("Duplicate point or partition limit");
                var copy=new ArrayList<>(result.points(context));copy.add(point);result.points.put(context,List.copyOf(copy));result.size++;
            }
            return result;
        } catch(IllegalArgumentException | NullPointerException invalid){throw new IOException("Malformed waypoint data",invalid);}
    }
    public void save(Path path) throws IOException {
        Properties p=new Properties();p.setProperty("schema","1");p.setProperty("count",""+size);int i=0;
        for(var partition:points.entrySet())for(Point point:partition.getValue()){
            String k="point."+(i++)+".";Context context=partition.getKey();
            p.setProperty(k+"scope",context.scope());p.setProperty(k+"dimension",context.dimension());
            p.setProperty(k+"id",point.id().toString());p.setProperty(k+"name",point.name());
            p.setProperty(k+"x",""+point.x());p.setProperty(k+"y",""+point.y());p.setProperty(k+"z",""+point.z());
            p.setProperty(k+"visible",""+point.visible());
        }
        Path parent=path.toAbsolutePath().getParent();Files.createDirectories(parent);
        Path tmp=Files.createTempFile(parent,"velow-waypoints-",".tmp");
        try {
            try { Files.setPosixFilePermissions(tmp,java.util.Set.of(java.nio.file.attribute.PosixFilePermission.OWNER_READ,java.nio.file.attribute.PosixFilePermission.OWNER_WRITE)); }
            catch(UnsupportedOperationException ignored){/* Atomic replacement still applies on non-POSIX systems. */}
            try(var writer=Files.newBufferedWriter(tmp)){p.store(writer,"VelowClient local waypoints | schema 1");}
            if(Files.size(tmp)>MAX_BYTES)throw new IOException("Waypoint file exceeds limit");
            try{Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException fallback){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
        } finally {Files.deleteIfExists(tmp);}
    }
    /** At most five nearest visible points. No I/O or sorting all points on the render thread. */
    public static final class Hud {
        private static final String[] EMPTY=new String[0];
        private Context context;
        private int revision=-1,heading;
        private long x,y,z;
        private String[] labels,lines=EMPTY;
        private String empty;
        public void reset(){context=null;revision=-1;lines=EMPTY;labels=null;}
        public String[] sample(Waypoints store,Context context,double x,double y,double z,double yaw,String[] directions,String empty){
            if(context==null || !coordinate(x,HORIZONTAL_LIMIT) || !coordinate(y,VERTICAL_LIMIT)
                    || !coordinate(z,HORIZONTAL_LIMIT) || !Double.isFinite(yaw)){reset();return EMPTY;}
            if(directions==null || directions.length!=8)throw new IllegalArgumentException("Eight relative directions required");
            long px=Math.round(x),py=Math.round(y),pz=Math.round(z);int heading=Math.floorMod((int)Math.round((yaw%360)/45),8);
            if(context.equals(this.context) && revision==store.revision() && this.x==px && this.y==py && this.z==pz
                    && this.heading==heading && labels==directions && Objects.equals(this.empty,empty))return lines;
            this.context=context;revision=store.revision();this.x=px;this.y=py;this.z=pz;this.heading=heading;labels=directions;this.empty=empty;
            Point[] nearest=new Point[MAX_HUD];double[] distances=new double[MAX_HUD];java.util.Arrays.fill(distances,Double.POSITIVE_INFINITY);int count=0;
            for(Point point:store.points(context))if(point.visible()){
                double dx=point.x()-px,dy=point.y()-py,dz=point.z()-pz,distance=dx*dx+dy*dy+dz*dz;
                int at=0;while(at<MAX_HUD && distance>=distances[at])at++;
                if(at==MAX_HUD)continue;
                for(int j=MAX_HUD-1;j>at;j--){nearest[j]=nearest[j-1];distances[j]=distances[j-1];}
                nearest[at]=point;distances[at]=distance;count=Math.min(MAX_HUD,count+1);
            }
            if(count==0){String[] next={empty};if(!java.util.Arrays.equals(lines,next))lines=next;return lines;}
            String[] next=new String[count];
            for(int i=0;i<count;i++){
                Point point=nearest[i];double dx=point.x()-px,dz=point.z()-pz;
                double bearing=Math.toDegrees(Math.atan2(-dx,dz));
                int sector=Math.floorMod((int)Math.round((bearing-heading*45)/45),8);
                // Minecraft positive yaw turns right; bearing-yaw is the relative turn to the point.
                String direction=dx==0 && dz==0?"":directions[sector];
                next[i]=point.name()+" · "+Math.round(Math.sqrt(distances[i]))+" m"+(direction.isEmpty()?"":" · "+direction);
            }
            if(!java.util.Arrays.equals(lines,next))lines=next;
            return lines;
        }
    }
}
