package io.github.velowgaw.velow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;

/** Two independent production games. No badge injection, player stand-ins or synthetic screenshot layers. */
final class PeerCheckSession {
    static final int PORT=25799;
    final boolean host="host".equals(System.getProperty("velow.peers"));
    final String role=host?"host":"guest", target=host?"VelowGuest":"Player123";
    final String picture=role+".png";
    private Process guest;
    private boolean captured;
    private volatile boolean found;
    private int settled,ticks;

    boolean started(){return guest!=null;}
    void launch() throws IOException {
        if(!host || guest!=null || !"true".equals(System.getenv("GITHUB_ACTIONS")))throw new AssertionError("CI host only");
        Path dir=Files.createDirectories(Path.of("guest")).toAbsolutePath();
        Files.copy(Path.of("options.txt"),dir.resolve("options.txt"));
        var args=List.of(System.getProperty("sun.java.command").split(" +"));
        if(!args.contains("--assetIndex") || !args.contains("--assetsDir"))throw new AssertionError("Missing Loom asset options");
        guest=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                "-Xmx1536m","-Dvelow.peers=guest","-Dvelow.expected="+System.getProperty("velow.expected"),
                "-Dfabric.addMods="+System.getProperty("fabric.addMods"),"-cp",System.getProperty("java.class.path"),
                "net.fabricmc.loader.impl.launch.knot.KnotClient","--username",target,"--accessToken","0",
                "--version",System.getProperty("velow.expected"),"--gameDir",dir.toString(),
                // At 854px the vanilla chat trust toast can cover both TAB badges on join.
                "--width","1280","--height","720",
                "--assetIndex",args.get(args.indexOf("--assetIndex")+1),"--assetsDir",args.get(args.indexOf("--assetsDir")+1),
                "--quickPlayMultiplayer","127.0.0.1:"+PORT).directory(dir.toFile()).inheritIO().start();
        Runtime.getRuntime().addShutdownHook(new Thread(()->{if(guest.isAlive())guest.destroy();}));
    }
    boolean finished(Object screen){
        if(++ticks>3000)throw new AssertionError("Peer timeout: "+role+" "+screen+" / "+Badges.status()+" settled="+settled+" captured="+captured);
        if(guest!=null && !guest.isAlive()){
            if(!found || guest.exitValue()!=0 || !Files.exists(Path.of("guest/guest.txt")))throw new AssertionError("Guest stopped: "+guest.exitValue());
            return true;
        }
        return false;
    }
    boolean bothReady(){return found && !host && Files.isRegularFile(Path.of("../host.txt"));}
    boolean settled(double x,double y,double z){
        // Each client looks at the other's real body, five blocks away on the same level.
        if(Math.abs(x)>.12 || Math.abs(y)>.25 || Math.abs(z-(host?5:-5))>.12){settled=0;return false;}
        return !captured && ++settled>=32;
    }
    void capturing(){captured=true;}
    void verify(){
        try{
            var image=ImageIO.read(Path.of(picture).toFile());
            int w=image.getWidth(),h=image.getHeight();
            if(w<1280 || h<720)throw new AssertionError("Peer capture too small for the join toast: "+w+"x"+h);
            int rows=0,head=0,tab=0;boolean inLogo=false;
            // The two blue V glyphs occupy separate TAB rows. Require another beside the remote nametag.
            for(int y=0;y<h/2;y++){
                int count=0;
                for(int x=w/2-128;x<w/2+128;x++){
                    int rgb=image.getRGB(x,y),r=rgb>>16&255,g=rgb>>8&255,b=rgb&255;
                    if(b>145 && b-r>95 && b-g>52)count++;
                }
                if(y<72){
                    if(!inLogo && count>0)rows++;
                    inLogo=count>0;tab+=count;
                }else if(y>h/4)head+=count;
            }
            if(rows<2 || tab<80 || head<35)throw new AssertionError(picture+" missing peer logo pixels: rows="+rows+" tab="+tab+" head="+head);
            String report=role+" saw "+target+" in TAB and nametag without relay";
            System.out.println(report);
            Files.writeString(Path.of(role+".txt"),report+"\nRendered two TAB badges and one remote nametag: "+tab+" / "+head+" pixels\n");
            found=true;
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
}
