package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.Waypoints;
import io.github.velowgaw.velow.ui.MenuViewport;
import io.github.velowgaw.velow.ui.ModuleSettingsScreen;
import io.github.velowgaw.velow.ui.WaypointScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.WorldPresets;
import org.lwjgl.glfw.GLFW;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import javax.imageio.ImageIO;

/** Own test-mod entry point. Never packaged in a production engine or routed through IntegrationCheck. */
public final class WaypointCheck implements ClientModInitializer {
    private static final Path POINTS=Path.of("config/velowclient-waypoints.properties");
    private static final Path MODULES=Path.of("config/velowclient-modules.properties");
    private final List<String> captures=new ArrayList<>();
    private int ticks,worldTicks,phase,wait;
    private boolean creating,created,done;
    private long bx,by,bz;
    private String[] cached;
    private Waypoints.Context context;
    private Waypoints.Point current,home;
    @Override public void onInitializeClient(){
        var loader=FabricLoader.getInstance();
        var root=loader.getModContainer("velowclient").orElseThrow();
        var engine=loader.getModContainer("velowclient_engine").orElseThrow();
        if(loader.isDevelopmentEnvironment() || !engine.getContainingMod().orElseThrow().equals(root)
                || root.getContainedMods().size()!=1 || !"1.21.4".equals(System.getProperty("velow.expected")))
            throw new AssertionError("Waypoint check requires the separate production 1.21.4 engine");
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            try{tick(client);}catch(Exception error){throw new AssertionError("Waypoint phase="+phase,error);}
        });
    }
    private void tick(MinecraftClient c) throws Exception {
        if(done)return;
        if(++ticks>3600)throw new AssertionError("Waypoint timeout: phase="+phase+" screen="+c.currentScreen);
        if(c.getOverlay()!=null)return;
        if(c.world==null || c.player==null){
            if(!creating && (c.currentScreen instanceof TitleScreen || c.currentScreen instanceof io.github.velowgaw.velow.ui.HomeScreen)){
                creating=true;c.options.getViewDistance().setValue(3);c.options.getSimulationDistance().setValue(5);
                c.options.tutorialStep=net.minecraft.client.tutorial.TutorialStep.NONE;
                CreateWorldScreen.class.getMethod("method_31130",MinecraftClient.class,Screen.class).invoke(null,c,c.currentScreen);
            }else if(!created && c.currentScreen instanceof CreateWorldScreen screen){
                created=true;var creator=screen.getWorldCreator();creator.setWorldName("Velow Waypoint CI");creator.setSeed("147");
                creator.setGenerateStructures(false);creator.setDifficulty(Difficulty.PEACEFUL);
                creator.setWorldType(creator.getNormalWorldTypes().stream().filter(t->t.preset()!=null && t.preset().matchesKey(WorldPresets.FLAT)).findFirst().orElseThrow());
                creator.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false,null);
                button(c,Text.translatable("selectWorld.create").getString(),false).onPress();
            }
            return;
        }
        if(++worldTicks<50 || !c.gameRenderer.getCamera().isReady())return;
        if(wait++<10)return;wait=0;
        GLFW.glfwSetCursorPos(c.getWindow().getHandle(),2,2);
        switch(phase++){
            case 0 -> {
                if(c.currentScreen!=null){phase--;return;}
                context=ClientTools.waypointContext();require(context!=null,"Missing integrated-save context");
                require(!ClientTools.OPTIONS.enabled(Feature.WAYPOINTS),"Waypoints enabled by default");
                require(ClientTools.WAYPOINTS.size()==0,"Expected isolated empty waypoint file");
                bx=Math.round(c.player.getX());by=Math.round(c.player.getY());bz=Math.round(c.player.getZ());
                ClientTools.OPTIONS.set(Feature.FPS,true);ClientTools.OPTIONS.cape(Modules.Cape.AURORA);
                ClientTools.OPTIONS.quickText("well played");ClientTools.OPTIONS.scale(125);require(ClientTools.save(),"Seed module preferences");
                c.setScreen(new ModuleSettingsScreen(null,Feature.WAYPOINTS));
            }
            case 1 -> {capture(c,"settings");click(c,"Manage waypoints");}
            case 2 -> {capture(c,"empty");click(c,"Add current position");}
            case 3 -> {replace(c,"Name · ","CI Current");}
            case 4 -> {
                capture(c,"current-form");click(c,"Save waypoint");current=point("CI Current");
                require(Math.abs(current.x()-c.player.getX())<.01 && Math.abs(current.y()-c.player.getY())<.01 && Math.abs(current.z()-c.player.getZ())<.01,"Current-position coordinates");
                persisted(1);click(c,"Add coordinates");
            }
            case 5 -> {
                replace(c,"Name · ","CI Home");replace(c,"X · ","1e309");replace(c,"Y · ",""+by);replace(c,"Z · ",""+(bz+10));
                click(c,"Save waypoint");require(ClientTools.WAYPOINTS.points(context).size()==1,"Invalid input mutated the store");
                button(c,"Save waypoint",false);
            }
            case 6 -> {capture(c,"invalid-coordinate");replace(c,"X · ",""+bx);click(c,"Save waypoint");home=point("CI Home");persisted(2);}
            case 7 -> {capture(c,"manager");click(c,"CI Home");replace(c,"Name · ","CI Renamed");click(c,"Save waypoint");
                var renamed=point("CI Renamed");require(renamed.id().equals(home.id()) && renamed.x()==home.x() && renamed.y()==home.y() && renamed.z()==home.z(),"Rename changed coordinates or identity");
                click(c,"Hide");require(!point("CI Current").visible(),"Hide failed");persisted(2);}
            case 8 -> {capture(c,"hidden");click(c,"Show");require(point("CI Current").visible(),"Show failed");
                click(c,"Delete");require(ClientTools.WAYPOINTS.points(context).size()==2,"Delete lacked confirmation");}
            case 9 -> {capture(c,"delete-confirm");click(c,"Confirm?");require(ClientTools.WAYPOINTS.points(context).size()==1,"Confirmed deletion failed");
                persisted(1);click(c,"Close");require(c.currentScreen instanceof ModuleSettingsScreen,"Manager parent not restored");}
            case 10 -> {preserved();click(c,"Close");require(c.currentScreen==null,"Settings did not close");
                ClientTools.OPTIONS.disableAll();ClientTools.OPTIONS.scale(100);ClientTools.OPTIONS.position(Feature.WAYPOINTS,new Modules.Position(0,0));c.player.setYaw(0);}
            case 11 -> {capture(c,"hud-off");ClientTools.OPTIONS.set(Feature.WAYPOINTS,true);require(ClientTools.save(),"Save opt-in");
                require(Modules.load(MODULES).enabled(Feature.WAYPOINTS),"Opt-in did not persist");}
            case 12 -> {
                cached=ClientTools.lines(Feature.WAYPOINTS);require(cached.length==1 && cached[0].equals("CI Renamed · 10 m · Ahead"),"Production cached HUD content: "+java.util.Arrays.toString(cached));
                capture(c,"hud-on");verifyHud();
            }
            case 13 -> {require(cached==ClientTools.lines(Feature.WAYPOINTS),"Unchanged HUD strings were rebuilt");
                ClientTools.OPTIONS.set(Feature.WAYPOINTS,false);require(ClientTools.save(),"Save opt-out");c.setScreen(new WaypointScreen(null));}
            case 14 -> {
                persisted(1);capture(c,"reopened");failedSave(c);
                for(int i=0;i<4;i++){
                    click(c,"Add coordinates");replace(c,"Name · ","CI Route "+(i+1));replace(c,"X · ",""+bx);
                    replace(c,"Y · ",""+by);replace(c,"Z · ",""+(bz+15+i*5));click(c,"Save waypoint");
                }
                preservedConsent();persisted(5);c.setScreen(null);ClientTools.OPTIONS.set(Feature.WAYPOINTS,true);
            }
            case 15 -> {
                var lines=ClientTools.lines(Feature.WAYPOINTS);require(lines.length==5 && lines[0].startsWith("CI Retry · 10 m") && lines[4].startsWith("CI Route 4 · 30 m"),"Nearest-five production HUD");
                capture(c,"hud-five");ClientTools.OPTIONS.set(Feature.WAYPOINTS,false);c.setScreen(new WaypointScreen(null));c.getWindow().setWindowedSize(720,480);
            }
            case 16 -> {capture(c,"manager-small");click(c,"Add coordinates");}
            case 17 -> {capture(c,"form-small");click(c,"Cancel");click(c,"Close");c.getWindow().setWindowedSize(1920,1080);}
            case 18 -> {
                require(ClientTools.save(),"Save final opt-out");require(!Modules.load(MODULES).enabled(Feature.WAYPOINTS),"Opt-out did not persist");
                String raw=Files.readString(POINTS);require(!raw.contains("Velow Waypoint CI") && !raw.contains("/saves/"),"Raw save identity leaked");
                var other=Waypoints.Context.of(Waypoints.Kind.SAVE,"other isolated save",context.dimension());
                var nether=new Waypoints.Context(context.scope(),"minecraft:the_nether");
                var server=Waypoints.Context.of(Waypoints.Kind.SERVER,"example.invalid:25565",context.dimension());
                require(ClientTools.WAYPOINTS.points(other).isEmpty() && ClientTools.WAYPOINTS.points(nether).isEmpty() && ClientTools.WAYPOINTS.points(server).isEmpty(),"Partition leakage");
                var report=new java.util.LinkedHashMap<String,Object>();report.put("schema",1);report.put("engine",System.getProperty("velow.expected"));
                report.put("java",Runtime.version().feature());report.put("productionSource","4a703fe29d63f8af1edb9a3ee34d6033b279dbe4");
                report.put("jarSha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(Path.of(System.getProperty("velow.testJar"))))));
                report.put("checks",List.of("production own-entry launch","settings navigation and opt-in preservation","current/custom finite-coordinate entry","invalid coordinate rejection","rename with fixed identity/coordinates","hide/show persisted","confirmed deletion","atomic file reload","failed-save file preservation, retained edits and close retry","save/server/dimension partition isolation","cached nearest-five distance/direction HUD and pixels","persisted opt-out","Full HD and narrow reachable controls","cape, quick-text, FPS and HUD preference preservation"));
                report.put("captures",captures);report.put("limits",List.of("1.21.4 CI software rendering only","No physical input/device or exact reference-settings parity claim","Other engines compile-tested only"));
                Files.writeString(Path.of("waypoint-check.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report));
                done=true;c.scheduleStop();
            }
            default -> throw new AssertionError("Unexpected waypoint stage");
        }
    }
    private Waypoints.Point point(String name){return ClientTools.WAYPOINTS.points(context).stream().filter(p->p.name().equals(name)).findFirst().orElseThrow();}
    private void persisted(int count) throws Exception {
        var loaded=Waypoints.load(POINTS);require(loaded.size()==count && loaded.points(context).equals(ClientTools.WAYPOINTS.points(context)),"Waypoint disk reload differs");
    }
    private static void preservedConsent(){require(!ClientTools.OPTIONS.enabled(Feature.WAYPOINTS),"Editing enabled the waypoint module");}
    private void failedSave(MinecraftClient c) throws Exception {
        byte[] before=Files.readAllBytes(POINTS);Path backup=POINTS.resolveSibling("waypoints-preserved.properties");
        click(c,"CI Renamed");replace(c,"Name · ","CI Retry");Files.move(POINTS,backup);
        try{
            Files.createDirectory(POINTS);Files.writeString(POINTS.resolve("blocker"),"isolated failure fixture");
            click(c,"Save waypoint");require(point("CI Retry").id().equals(home.id()),"Failed save lost the in-memory edit");
            require(java.util.Arrays.equals(before,Files.readAllBytes(backup)),"Failed save changed preserved file bytes");
        }finally{
            Files.deleteIfExists(POINTS.resolve("blocker"));Files.deleteIfExists(POINTS);Files.move(backup,POINTS);
        }
        require(Waypoints.load(POINTS).points(context).get(0).name().equals("CI Renamed"),"Failed-save original data changed");
        click(c,"Close");persisted(1);require(Waypoints.load(POINTS).points(context).get(0).name().equals("CI Retry"),"Close did not retry retained edits");
        preservedConsent();c.setScreen(new WaypointScreen(null));
    }
    private void preserved() throws Exception {
        for(var options:new Modules[]{ClientTools.OPTIONS,Modules.load(MODULES)})
            require(!options.enabled(Feature.WAYPOINTS) && options.enabled(Feature.FPS) && options.cape()==Modules.Cape.AURORA
                    && options.quickText().equals("well played") && options.scale()==125,"Unrelated preferences or module consent changed");
    }
    private static PressableWidget button(MinecraftClient c,String name,boolean prefix){
        return c.currentScreen.children().stream().filter(x->x instanceof PressableWidget).map(x->(PressableWidget)x)
                .filter(x->prefix?x.getMessage().getString().startsWith(name):x.getMessage().getString().equals(name)).findFirst()
                .orElseThrow(()->new AssertionError("Missing control: "+name+" in "+c.currentScreen));
    }
    private static MenuViewport view(MinecraftClient c){var w=c.getWindow();return MenuViewport.of(w.getFramebufferWidth(),w.getFramebufferHeight(),w.getScaledWidth(),w.getScaledHeight(),VelowClient.LOOK.uiScale());}
    private static void click(MinecraftClient c,String name){click(c,button(c,name,false));}
    private static void click(MinecraftClient c,PressableWidget b){
        var v=view(c);double x=b.getX()+b.getWidth()/2.0,y=b.getY()+b.getHeight()/2.0;
        require(b.active && x>=0 && y>=0 && x<v.width() && y<v.height(),"Unreachable control: "+b.getMessage().getString());
        require(c.currentScreen.mouseClicked(x*v.scaleX(),y*v.scaleY(),0),"Scaled tap missed: "+b.getMessage().getString());
    }
    private static void replace(MinecraftClient c,String prefix,String text){
        click(c,button(c,prefix,true));for(int i=0;i<64;i++)c.currentScreen.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);
        for(char ch:text.toCharArray())require(c.currentScreen.charTyped(ch,0),"Character not handled");
    }
    private void capture(MinecraftClient c,String name) throws Exception {
        String file="waypoint-"+name+".png";
        try(var image=ScreenshotRecorder.takeScreenshot(c.getFramebuffer())){image.writeTo(Path.of(file));}
        BufferedImage image=ImageIO.read(Path.of(file).toFile());require(image!=null,"Missing screenshot");
        boolean small=name.endsWith("small");require(image.getWidth()==(small?720:1920) && image.getHeight()==(small?480:1080),"Screenshot dimensions: "+file);
        if(c.currentScreen instanceof WaypointScreen || c.currentScreen instanceof ModuleSettingsScreen){
            var v=view(c);var pixels=MenuViewport.of(image.getWidth(),image.getHeight(),image.getWidth(),image.getHeight(),VelowClient.LOOK.uiScale());int ink=0;
            for(var child:c.currentScreen.children())if(child instanceof PressableWidget b){
                require(b.getX()>=0 && b.getY()>=0 && b.getX()+b.getWidth()<=v.width() && b.getY()+b.getHeight()<=v.height(),"Clipped manager control: "+b.getMessage().getString());
                for(int y=pixels.screenTop(b.getY());y<pixels.screenBottom(b.getY()+b.getHeight());y++)for(int x=pixels.screenLeft(b.getX());x<pixels.screenRight(b.getX()+b.getWidth());x++){
                    int rgb=image.getRGB(x,y);if((rgb>>16&255)>160 && (rgb>>8&255)>160 && (rgb&255)>160)ink++;
                }
            }
            require(ink>40,"No visible manager text: "+file);
        }
        captures.add(file);
    }
    private static void verifyHud() throws Exception {
        BufferedImage off=ImageIO.read(Path.of("waypoint-hud-off.png").toFile()),on=ImageIO.read(Path.of("waypoint-hud-on.png").toFile());int changed=0,ink=0;
        for(int y=0;y<50;y++)for(int x=0;x<500;x++){
            int a=off.getRGB(x,y),b=on.getRGB(x,y);if(a!=b)changed++;
            if((b>>16&255)>190 && (b>>8&255)>190 && (b&255)>190 && a!=b)ink++;
        }
        require(changed>200 && ink>20,"Waypoint HUD pixels absent: changed="+changed+" ink="+ink);
    }
    private static void require(boolean pass,String message){if(!pass)throw new AssertionError(message);}
}
