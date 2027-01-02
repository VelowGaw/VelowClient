package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;

class WaypointsTest {
    @TempDir Path temp;
    private static final String OVERWORLD="minecraft:overworld",NETHER="minecraft:the_nether";
    private static final String[] DIRECTIONS={"Ahead","Ahead right","Right","Back right","Back","Back left","Left","Ahead left"};
    private static Waypoints.Context context(){return Waypoints.Context.of(Waypoints.Kind.SERVER,"Example.test:25565",OVERWORLD);}
    @Test void identitiesAreNamespacedAndDimensionPartitionsNeverLeak(){
        var a=context();var b=Waypoints.Context.of(Waypoints.Kind.SERVER,"other.test:25565",OVERWORLD);
        var nether=Waypoints.Context.of(Waypoints.Kind.SERVER,"example.test:25565",NETHER);
        var save=Waypoints.Context.of(Waypoints.Kind.SAVE,"example.test:25565",OVERWORLD);
        assertEquals(a,Waypoints.Context.of(Waypoints.Kind.SERVER," EXAMPLE.TEST:25565 ",OVERWORLD));
        assertNotEquals(a,b);assertNotEquals(a,nether);assertNotEquals(a,save);
        var store=new Waypoints();var p=store.add(a,"Home",1,64,3);
        for(var partition:List.of(b,nether,save)){assertTrue(store.points(partition).isEmpty());assertFalse(store.remove(partition,p.id()));assertFalse(store.rename(partition,p.id(),"Stolen"));}
        assertEquals("Home",store.points(a).get(0).name());
    }
    @Test void atomicRoundTripRetainsAllPartitionsCoordinatesVisibilityAndIdsWithoutRawIdentities() throws Exception {
        var store=new Waypoints();var a=context();var b=Waypoints.Context.of(Waypoints.Kind.SAVE,"/private/saves/Secret World",NETHER);
        var first=store.add(a,"Home base",1.25,-64,3.5);store.visible(a,first.id(),false);
        var second=store.add(b,"Portal",-234.5,120,-2);Path file=temp.resolve("velowclient-waypoints.properties");store.save(file);
        var loaded=Waypoints.load(file);assertEquals(2,loaded.size());assertEquals(store.points(a),loaded.points(a));assertEquals(List.of(second),loaded.points(b));
        String raw=Files.readString(file);assertFalse(raw.contains("Example"));assertFalse(raw.contains("example.test"));assertFalse(raw.contains("Secret World"));assertFalse(raw.contains("/private/saves"));
        store.rename(a,first.id(),"Renamed");store.save(file);assertEquals("Renamed",Waypoints.load(file).points(a).get(0).name());
        try(var files=Files.list(temp)){assertEquals(1,files.count());}
    }
    @Test void mutationsUseImmutableStablePartitionSnapshots(){
        var store=new Waypoints();var a=context();var point=store.add(a,"Original",0,0,0);var before=store.points(a);
        assertSame(before,store.points(a));assertThrows(UnsupportedOperationException.class,()->before.clear());
        int revision=store.revision();store.rename(a,point.id(),"Original");assertEquals(revision,store.revision());assertSame(before,store.points(a));
        assertTrue(store.rename(a,point.id(),"New name"));assertEquals("Original",before.get(0).name());assertEquals("New name",store.points(a).get(0).name());
        store.visible(a,point.id(),false);assertFalse(store.points(a).get(0).visible());assertTrue(store.remove(a,point.id()));assertEquals(0,store.size());assertTrue(store.points(a).isEmpty());
    }
    @Test void namesKeepUnicodeAndSpacesButRemoveFormattingControlsAndEnforceCodePointLimit(){
        assertEquals("Home base",Waypoints.cleanName("  Home base  "));
        assertEquals("ABCD",Waypoints.cleanName("A\nB\u00a7C\u202eD\u0000"));
        String astral=new String(Character.toChars(0x1f30d));String clean=Waypoints.cleanName(astral.repeat(100));assertEquals(48,clean.codePointCount(0,clean.length()));
        var store=new Waypoints();assertThrows(IllegalArgumentException.class,()->store.add(context()," ",0,0,0));assertEquals(0,store.size());
    }
    @Test void allCoordinatesAreFiniteAndBoundsApplyWithoutClampingOrPartialMutation(){
        var store=new Waypoints();var a=context();
        store.add(a,"Edge",-30_000_000,-2048,30_000_000);store.add(a,"Other edge",30_000_000,2048,-30_000_000);
        for(double bad:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,30_000_001}){
            assertThrows(IllegalArgumentException.class,()->store.add(a,"Bad X",bad,0,0));assertThrows(IllegalArgumentException.class,()->store.add(a,"Bad Z",0,0,bad));
        }
        assertThrows(IllegalArgumentException.class,()->store.add(a,"High",0,2048.01,0));assertEquals(2,store.size());
        assertEquals(-12.5,Waypoints.parseCoordinate(" -12.5 "));
        for(String bad:new String[]{"","NaN","Infinity","30000001","9".repeat(33),"1,000"})assertThrows(IllegalArgumentException.class,()->Waypoints.parseCoordinate(bad),bad);
    }
    @Test void contextAndTotalLimitsAreEnforcedAndDeletionReturnsCapacity(){
        var store=new Waypoints();var first=context();
        for(int j=0;j<4;j++){
            var c=j==0?first:Waypoints.Context.of(Waypoints.Kind.SAVE,"world"+j,OVERWORLD);
            for(int i=0;i<Waypoints.MAX_PER_CONTEXT;i++)store.add(c,"Point "+i,i,0,0);
            assertFalse(store.canAdd(c));assertThrows(IllegalStateException.class,()->store.add(c,"Overflow",0,0,0));
        }
        assertEquals(Waypoints.MAX_POINTS,store.size());var other=Waypoints.Context.of(Waypoints.Kind.SAVE,"new",OVERWORLD);assertFalse(store.canAdd(other));
        store.remove(first,store.points(first).get(0).id());assertTrue(store.canAdd(other));store.add(other,"Available",0,0,0);assertEquals(256,store.size());
    }
    @Test void missingFileIsEmptyButUnknownSchemaAndOversizedOrMalformedFilesAreRejected() throws Exception {
        Path file=temp.resolve("points");assertEquals(0,Waypoints.load(file).size());
        for(String raw:new String[]{"schema=2\ncount=0\n","schema=1\ncount=257\n","schema=1\ncount=-1\n","schema=1\ncount=1\n","schema=1\ncount=bad\n","schema=1\ncount=0\nbad=\\uXXXX\n"}){
            Files.writeString(file,raw);assertThrows(IOException.class,()->Waypoints.load(file));assertEquals(raw,Files.readString(file));
        }
        Files.writeString(file,"x".repeat((int)Waypoints.MAX_BYTES+1));assertThrows(IOException.class,()->Waypoints.load(file));
    }
    @Test void schemaRejectsInvalidPointCoordinatesVisibilityIdentityAndDuplicates() throws Exception {
        Path file=temp.resolve("points");var store=new Waypoints();store.add(context(),"Home",1,64,3);store.save(file);
        String good=Files.readString(file);
        for(String key:List.of("x","y","scope","dimension","visible","id")){
            Properties properties=new Properties();properties.load(new java.io.StringReader(good));
            properties.setProperty("point.0."+key,switch(key){case "x"->"NaN";case "y"->"2049";case "scope"->"../server";case "dimension"->"../world";case "visible"->"yes";default->"bad-id";});
            try(var writer=Files.newBufferedWriter(file)){properties.store(writer,"");}assertThrows(IOException.class,()->Waypoints.load(file),key);
        }
        Properties duplicate=new Properties();duplicate.load(new java.io.StringReader(good));duplicate.setProperty("count","2");
        for(String key:List.of("x","y","z","scope","dimension","name","visible","id"))duplicate.setProperty("point.1."+key,duplicate.getProperty("point.0."+key));
        try(var writer=Files.newBufferedWriter(file)){duplicate.store(writer,"");}assertThrows(IOException.class,()->Waypoints.load(file));
    }
    @Test void hudShowsNearestFiveVisiblePointsFromOnlyTheCurrentPartition(){
        var store=new Waypoints();var a=context();
        for(int i=9;i>=1;i--)store.add(a,"Point "+i,0,0,i*10);
        var hidden=store.add(a,"Hidden",0,0,1);store.visible(a,hidden.id(),false);
        store.add(Waypoints.Context.of(Waypoints.Kind.SERVER,"other",OVERWORLD),"Other server",0,0,0);
        String[] lines=new Waypoints.Hud().sample(store,a,0,0,0,0,DIRECTIONS,"Empty");assertEquals(5,lines.length);
        for(int i=0;i<5;i++)assertEquals("Point "+(i+1)+" · "+((i+1)*10)+" m · Ahead",lines[i]);
    }
    @Test void hudUsesThreeDimensionalDistanceAndCorrectRelativeMinecraftYaw(){
        var store=new Waypoints();var a=context();store.add(a,"West",-3,4,0);var hud=new Waypoints.Hud();
        assertEquals("West · 5 m · Right",hud.sample(store,a,0,0,0,0,DIRECTIONS,"Empty")[0]);
        assertEquals("West · 5 m · Ahead",hud.sample(store,a,0,0,0,90,DIRECTIONS,"Empty")[0]);
        assertEquals("West · 5 m · Back",hud.sample(store,a,0,0,0,-90,DIRECTIONS,"Empty")[0]);
        assertEquals("West · 5 m · Left",hud.sample(store,a,0,0,0,180,DIRECTIONS,"Empty")[0]);
    }
    @Test void hudCachesUnchangedQuantizedStateAndInvalidatesOnPointVisibilityLanguageAndLifecycle(){
        var store=new Waypoints();var a=context();var point=store.add(a,"Home",0,0,10);var hud=new Waypoints.Hud();
        String[] first=hud.sample(store,a,0,0,0,0,DIRECTIONS,"Empty");assertSame(first,hud.sample(store,a,.1,.1,.1,1,DIRECTIONS,"Empty"));
        store.rename(a,point.id(),"New");assertNotSame(first,hud.sample(store,a,0,0,0,0,DIRECTIONS,"Empty"));
        String[] localized=DIRECTIONS.clone();localized[0]="Depan";assertTrue(hud.sample(store,a,0,0,0,0,localized,"Kosong")[0].endsWith("Depan"));
        store.visible(a,point.id(),false);assertArrayEquals(new String[]{"Empty"},hud.sample(store,a,0,0,0,0,DIRECTIONS,"Empty"));
        assertEquals(0,hud.sample(store,null,0,0,0,0,DIRECTIONS,"Empty").length);
        assertEquals(0,hud.sample(store,a,Double.NaN,0,0,0,DIRECTIONS,"Empty").length);
        assertArrayEquals(new String[]{"Empty"},hud.sample(store,a,0,0,0,0,DIRECTIONS,"Empty"));
    }
    @Test void waypointsPreferencesRemainOptInAndPreserveExistingCapeHudAndQuickText() throws Exception {
        Path file=temp.resolve("modules");Files.writeString(file,"FPS=true\nLOCAL_CAPE=AURORA\nQUICK_MESSAGE=well played\nHUD_SCALE=125\n");
        var old=Modules.load(file);assertFalse(old.enabled(Modules.Feature.WAYPOINTS));assertTrue(old.enabled(Modules.Feature.FPS));assertEquals(Modules.Cape.AURORA,old.cape());
        old.set(Modules.Feature.WAYPOINTS,true);old.position(Modules.Feature.WAYPOINTS,new Modules.Position(720,360));old.save(file);var loaded=Modules.load(file);
        assertTrue(loaded.enabled(Modules.Feature.WAYPOINTS));assertEquals(new Modules.Position(720,360),loaded.position(Modules.Feature.WAYPOINTS));
        assertTrue(loaded.enabled(Modules.Feature.FPS));assertEquals(Modules.Cape.AURORA,loaded.cape());assertEquals("well played",loaded.quickText());assertEquals(125,loaded.scale());
    }
}
