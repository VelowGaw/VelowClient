package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.ChatActions;
import io.github.velowgaw.velow.modules.ClickWindow;
import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.KeySettings;
import io.github.velowgaw.velow.modules.Readouts;
import io.github.velowgaw.velow.modules.ZoomState;
import io.github.velowgaw.velow.modules.Waypoints;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;

/** Tick-owned utilities. HUD render only consumes cached strings; disabled features do no sampling. */
public final class ClientTools {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("velowclient-modules.properties");
    public static final Modules OPTIONS = load();
    private static final Path WAYPOINT_FILE=FabricLoader.getInstance().getConfigDir().resolve("velowclient-waypoints.properties");
    private static boolean waypointWritable=true;
    public static final Waypoints WAYPOINTS=loadWaypoints();
    private static final Waypoints.Hud WAYPOINT_HUD=new Waypoints.Hud();
    private static Waypoints.Context waypointContext;
    private static Object waypointConnection,waypointWorld,waypointLanguage;
    private static String[] waypointDirections;
    private static String waypointEmpty;

    private static final EnumMap<Feature,String[]> LINES = new EnumMap<>(Feature.class);
    private static final String[] EMPTY = new String[0];
    private static final EquipmentSlot[] ARMOR_SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    private static final ChatActions CHAT = new ChatActions();
    private static final ClickWindow LEFT = new ClickWindow(), RIGHT = new ClickWindow();
    private static final ZoomState ZOOM = new ZoomState();
    private static final Readouts READOUTS = new Readouts();
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static KeyBinding quick, zoom;
    private static boolean zoomHeld;
    private static Object connection, world;
    private static int ticks, combo;
    private static int keyMask;
    private static String dimensionId;
    private static long lastAttack;
    private static double reach;
    private static boolean attackDown, sneakDown, sneaking, sprintOwned;
    public static String warning = "";

    private ClientTools() {}
    private static Modules load() {
        try { return Modules.load(FILE); }
        catch (IOException e) { LoggerFactory.getLogger("VelowClient").warn("Could not read module preferences; utilities remain off",e); return new Modules(); }
    }
    private static Waypoints loadWaypoints(){
        try{return Waypoints.load(WAYPOINT_FILE);}
        catch(IOException error){
            waypointWritable=false;
            LoggerFactory.getLogger("VelowClient").warn("Could not read local waypoints; existing file will be preserved",error);
            return new Waypoints();
        }
    }
    public static boolean waypointsWritable(){return waypointWritable;}
    public static boolean saveWaypoints(){
        if(!waypointWritable)return false;
        try{WAYPOINTS.save(WAYPOINT_FILE);return true;}
        catch(IOException error){LoggerFactory.getLogger("VelowClient").warn("Could not save local waypoints",error);return false;}
    }
    /** Cached per connection/world. No server address or save path is written to the waypoint file. */
    public static Waypoints.Context waypointContext(){
        var c=MinecraftClient.getInstance();
        if(c.world==null || c.player==null){waypointContext=null;waypointWorld=null;waypointConnection=null;return null;}
        Object handler=c.getNetworkHandler();
        if(waypointContext!=null && waypointWorld==c.world && waypointConnection==handler)return waypointContext;
        waypointWorld=c.world;waypointConnection=handler;waypointContext=null;
        String identity;Waypoints.Kind kind;
        if(c.isInSingleplayer()){
            var server=c.getServer();if(server==null)return null;
            identity=server.getSavePath(net.minecraft.util.WorldSavePath.ROOT).toAbsolutePath().normalize().toString();kind=Waypoints.Kind.SAVE;
        }else{
            var server=c.getCurrentServerEntry();if(server==null || server.address==null || server.address.isBlank())return null;
            identity=server.address;kind=Waypoints.Kind.SERVER;
        }
        return waypointContext=Waypoints.Context.of(kind,identity,c.world.getRegistryKey().getValue().toString());
    }
    public static boolean save() {
        try { OPTIONS.save(FILE); return true; }
        catch (IOException e) { LoggerFactory.getLogger("VelowClient").warn("Could not save module preferences",e); return false; }
    }
    public static void init() {
        quick = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.velowclient.quick_text",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.velowclient"));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.velowclient.zoom",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_C,"category.velowclient"));
        HudRenderCallback.EVENT.register((g,delta) -> io.github.velowgaw.velow.ui.HudOverlay.render(g));
        ClientReceiveMessageEvents.GAME.register((message,overlay) -> {
            if (!overlay && OPTIONS.enabled(Feature.AUTO_GG))
                CHAT.systemMessage(message.getString(),System.nanoTime(),MinecraftClient.getInstance().getNetworkHandler(),true);
        });
    }
    public static String[] lines(Feature f) { return LINES.getOrDefault(f,EMPTY); }
    public static int keyMask() { return keyMask; }
    public static int currentFps() { return READOUTS.current(); }
    public static String displayName(Feature f) { return net.minecraft.client.resource.language.I18n.translate("velow.module."+f.key()); }
    /** One eligibility policy for replacing Vanilla and painting the replacement. */
    public static boolean customCrosshair() {
        if(!OPTIONS.enabled(Feature.CROSSHAIR))return false;
        var c=MinecraftClient.getInstance();
        return c.world!=null && c.player!=null && c.currentScreen==null && c.getOverlay()==null
                && !c.options.hudHidden && !c.player.isSpectator()
                && c.options.getPerspective()==net.minecraft.client.option.Perspective.FIRST_PERSON;
    }
    public static double zoomFov(double original) {
        if (!OPTIONS.enabled(Feature.ZOOM)) { clearZoom(); return original; }
        var c=MinecraftClient.getInstance();
        if (!zoomAllowed(c)) { clearZoom(); return original; }
        while(zoom!=null && zoom.wasPressed()) { /* Raw presses own toggle mode; ignore repeat counts. */ }
        return original*ZOOM.sample(true,zoomHeld,
                OPTIONS.zoomHold(),OPTIONS.zoomSmooth(),OPTIONS.zoomFactor(),System.nanoTime());
    }
    public static void zoomKey(int key,int scan,int action) {
        if(zoom==null || !OPTIONS.enabled(Feature.ZOOM) || !zoom.matchesKey(key,scan))return;
        zoomInput(action);
    }
    /** Keep raw mouse codes: native SDL codes must not be normalized to legacy/CPS numbers. */
    public static void zoomMouse(int button,int action) {
        if(zoom==null || !OPTIONS.enabled(Feature.ZOOM))return;
        if(KeyBindingHelper.getBoundKeyOf(zoom).equals(InputUtil.Type.MOUSE.createFromCode(button)))
            zoomInput(action);
    }
    private static void zoomInput(int action) {
        if(action==GLFW.GLFW_RELEASE) { zoomHeld=false;return; }
        if(action!=GLFW.GLFW_PRESS || !zoomAllowed(MinecraftClient.getInstance()))return;
        // Older Minecraft maps only one binding per key; C also belongs to Vanilla's toolbar.
        // Own this module's physical state instead of mutating or depending on that shared map.
        zoomHeld=true;ZOOM.press(OPTIONS.zoomHold());
    }
    private static boolean zoomAllowed(MinecraftClient c) {
        return zoom!=null && c.player!=null && c.world!=null && c.currentScreen==null
                && c.getOverlay()==null && c.isWindowFocused() && !c.isPaused();
    }
    private static void clearZoom() {
        zoomHeld=false;ZOOM.reset();
        while(zoom!=null && zoom.wasPressed()) { /* Never replay a disabled/menu press. */ }
    }
    public static void tick(MinecraftClient c) {
        Object handler=c.getNetworkHandler();
        if (handler!=connection || world!=c.world) {
            connection=handler; world=c.world; CHAT.reset(handler); LEFT.clear(); RIGHT.clear(); LINES.clear();
            combo=ticks=0; attackDown=sneakDown=sneaking=sprintOwned=false; warning="";
            keyMask=0;dimensionId=null;WAYPOINT_HUD.reset();waypointContext=null;waypointWorld=null;waypointConnection=null;
            clearZoom();
        }
        if(!OPTIONS.enabled(Feature.ZOOM) || c.player==null || c.world==null || c.currentScreen!=null
                || c.getOverlay()!=null || !c.isWindowFocused() || c.isPaused())clearZoom();
        if(c.player==null || c.world==null) {keyMask=0;return;}
        if(!OPTIONS.enabled(Feature.KEYSTROKES))keyMask=0;
        if(!OPTIONS.anyEnabled()) {
            if(sprintOwned && !c.options.sprintKey.isPressed()) c.player.setSprinting(false);
            sprintOwned=false;warning="";attackDown=false;
            LEFT.clear();RIGHT.clear();combo=0;reach=0;
            while(quick!=null && quick.wasPressed()) { /* Drop stale opt-out presses. */ }
            return;
        }
        boolean active=c.currentScreen==null && c.isWindowFocused() && !c.isPaused();
        long now=System.nanoTime();
        var p=c.player;
        if(OPTIONS.enabled(Feature.REACH) || OPTIONS.enabled(Feature.COMBO)) {
            boolean attack=c.options.attackKey.isPressed();
            if(active && attack && !attackDown) {
                if(c.crosshairTarget instanceof EntityHitResult hit) {
                    reach=p.getEyePos().distanceTo(hit.getPos()); combo=now-lastAttack<3_000_000_000L?combo+1:1; lastAttack=now;
                }
            }
            attackDown=attack;
            if(now-lastAttack>3_000_000_000L) combo=0;
        } else { attackDown=false; combo=0; reach=0; }
        if(OPTIONS.enabled(Feature.SPRINT) && active && c.options.forwardKey.isPressed()
                && !p.isSneaking() && !p.isUsingItem() && !p.horizontalCollision && !p.isTouchingWater()
                && (p.getHungerManager().getFoodLevel()>6 || p.getAbilities().allowFlying)) {
            if(!p.isSprinting()) { p.setSprinting(true); sprintOwned=true; }
        } else if(sprintOwned) {
            if(!c.options.sprintKey.isPressed()) p.setSprinting(false);
            sprintOwned=false;
        }
        String message=CHAT.poll(now,handler,OPTIONS.enabled(Feature.AUTO_GG),active);
        if(message!=null) c.getNetworkHandler().sendChatMessage(message);
        while(quick!=null && quick.wasPressed()) sendQuick(active,now);
        // Key feedback follows game ticks; the remaining values sample at 5 Hz, never per FPS.
        if(OPTIONS.enabled(Feature.KEYSTROKES)) sample(c,Feature.KEYSTROKES,now);
        if(++ticks%4!=0) return;
        for(var f:OPTIONS.hud()) if(f!=Feature.KEYSTROKES) sample(c,f,now);
        warning="";
        if(OPTIONS.enabled(Feature.TOOL_WARNING)) {
            var held=p.getMainHandStack();
            if(held.isDamageable() && held.getMaxDamage()-held.getDamage()<=Math.max(10,held.getMaxDamage()/10))
                warning=held.getName().getString()+" · "+(held.getMaxDamage()-held.getDamage())+" durability";
        }
    }
    /** Called for every physical mouse press, not the 20 Hz tick sample (which loses fast clicks). */
    public static void mousePress(int button) {
        if(!OPTIONS.enabled(Feature.CPS) || (button!=0 && button!=1)) return;
        var c=MinecraftClient.getInstance();
        if(c.player==null || c.world==null || c.currentScreen!=null || !c.isWindowFocused() || c.isPaused()) return;
        (button==0?LEFT:RIGHT).click(System.nanoTime());
    }
    public static void sendQuick(boolean active,long now) {
        var c=MinecraftClient.getInstance();
        if(!OPTIONS.enabled(Feature.QUICK_TEXT) || c.getNetworkHandler()==null) return;
        String text=CHAT.quick(OPTIONS.quickText(),now,active);
        if(text!=null) c.getNetworkHandler().sendChatMessage(text);
    }
    public static boolean sneak(boolean physical) {
        var c=MinecraftClient.getInstance();
        if(!OPTIONS.enabled(Feature.TOGGLE_SNEAK) || c.currentScreen!=null || !c.isWindowFocused()) {
            sneakDown=physical;sneaking=false;return physical;
        }
        if(physical && !sneakDown)sneaking=!sneaking;
        sneakDown=physical;return sneaking;
    }
    private static void line(Feature f,String value) {
        String[] old=LINES.get(f);
        if(old==null || old.length!=1 || !old[0].equals(value)) LINES.put(f,new String[]{value});
    }
    private static String decimal(double value) { long n=Math.round(value*10); return n/10+"."+Math.abs(n%10); }
    private static void sample(MinecraftClient c,Feature f,long now) {
        var p=c.player;
        switch(f) {
            case FPS -> {
                var display=OPTIONS.readout(f);
                var data=READOUTS.fps(c.getCurrentFps(),VelowClient.BUDGET.averageFps(),VelowClient.BUDGET.minimumFps(),
                        display.average()?net.minecraft.client.resource.language.I18n.translate("velow.fps.average"):null,
                        display.minimum()?net.minecraft.client.resource.language.I18n.translate("velow.fps.minimum"):null);
                if(LINES.get(f)!=data)LINES.put(f,data);
            }
            case COORDINATES -> {
                var display=OPTIONS.coordinates();
                if(dimensionId==null)dimensionId=c.world.getRegistryKey().getValue().toString();
                var data=display.sample(p.getX(),p.getBlockY(),p.getZ(),dimensionId,
                        display.direction()?p.getHorizontalFacing().asString():"",
                        display.biome()?c.world.getBiome(p.getBlockPos()).getKey().map(k->k.getValue().getPath()).orElse("--"):"");
                if(LINES.get(f)!=data)LINES.put(f,data);
            }
            case WAYPOINTS -> {
                Object language=net.minecraft.util.Language.getInstance();
                if(waypointDirections==null || waypointLanguage!=language){
                    waypointLanguage=language;waypointDirections=new String[8];
                    for(int i=0;i<8;i++)waypointDirections[i]=net.minecraft.client.resource.language.I18n.translate("velow.waypoints.direction."+i);
                    waypointEmpty=net.minecraft.client.resource.language.I18n.translate("velow.waypoints.empty_hud");
                }
                var data=WAYPOINT_HUD.sample(WAYPOINTS,waypointContext(),p.getX(),p.getY(),p.getZ(),p.getYaw(),waypointDirections,waypointEmpty);
                if(LINES.get(f)!=data)LINES.put(f,data);
            }
            case DIRECTION -> line(f,p.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT));
            case SPEED -> line(f,decimal(p.getVelocity().horizontalLength()*20)+" m/s");
            case PING -> { var e=c.getNetworkHandler().getPlayerListEntry(p.getUuid()); line(f,e==null?"-- ms":e.getLatency()+" ms"); }
            case MEMORY -> { var r=Runtime.getRuntime(); line(f,(r.totalMemory()-r.freeMemory())/1048576+" / "+r.maxMemory()/1048576+" MiB"); }
            case CLOCK -> line(f,LocalTime.now().format(CLOCK));
            case DAY -> line(f,displayName(f)+" "+(c.world.getTimeOfDay()/24000+1));
            case BIOME -> line(f,c.world.getBiome(p.getBlockPos()).getKey().map(k->k.getValue().getPath().replace('_',' ')).orElse("--"));
            case SERVER -> line(f,c.isInSingleplayer()?"Singleplayer":c.getCurrentServerEntry()==null?"Multiplayer":c.getCurrentServerEntry().name);
            case SATURATION -> line(f,displayName(f)+" "+decimal(p.getHungerManager().getSaturationLevel()));
            case KEYSTROKES -> {
                keyMask=c.currentScreen!=null || !c.isWindowFocused() || c.isPaused()?0:
                        (c.options.forwardKey.isPressed()?KeySettings.FORWARD:0)|(c.options.leftKey.isPressed()?KeySettings.LEFT:0)
                        |(c.options.backKey.isPressed()?KeySettings.BACK:0)|(c.options.rightKey.isPressed()?KeySettings.RIGHT:0)
                        |(c.options.attackKey.isPressed()?KeySettings.ATTACK:0)|(c.options.useKey.isPressed()?KeySettings.USE:0)
                        |(c.options.jumpKey.isPressed()?KeySettings.JUMP:0)|(p.isSprinting()?KeySettings.SPRINT:0);
                line(f,(keyMask&KeySettings.SPRINT)!=0?"SPRINT":"WASD");
            }
            case CPS -> line(f,LEFT.count(now)+" / "+RIGHT.count(now)+" CPS");
            case REACH -> line(f,displayName(f)+" "+decimal(reach)+" m");
            case COMBO -> line(f,displayName(f)+" "+combo);
            case PACKS -> line(f,displayName(f)+" "+c.getResourcePackManager().getEnabledProfiles().size());
            case ACTIVE_MODULES -> {
                var names=new java.util.ArrayList<String>();
                for(var module:OPTIONS.active()) if(module!=Feature.ACTIVE_MODULES) names.add(displayName(module));
                lines(f,names.isEmpty()?new String[]{displayName(f)+" --"}:names.toArray(String[]::new));
            }
            case ARMOR -> {
                var result=new java.util.ArrayList<String>(4);
                for(var slot:ARMOR_SLOTS) { var s=p.getEquippedStack(slot); if(!s.isEmpty()) result.add(s.getName().getString()+(s.isDamageable()?" "+(s.getMaxDamage()-s.getDamage()):"")); }
                lines(f,result.isEmpty()?new String[]{displayName(f)+" --"}:result.toArray(String[]::new));
            }
            case EFFECTS -> {
                var result=new java.util.ArrayList<String>(8);
                for(var effect:p.getStatusEffects()) {
                    if(result.size()==8) break;
                    result.add(net.minecraft.text.Text.translatable(effect.getTranslationKey()).getString()+" "+(effect.getAmplifier()+1)+" · "+Math.max(0,effect.getDuration()/20)+"s");
                }
                lines(f,result.isEmpty()?new String[]{displayName(f)+" --"}:result.toArray(String[]::new));
            }
            default -> { }
        }
    }
    private static void lines(Feature f,String[] lines) {
        if(!java.util.Arrays.equals(LINES.get(f),lines)) LINES.put(f,lines);
    }
}
