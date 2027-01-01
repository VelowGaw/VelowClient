package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticAnimationTest {
    private static CosmeticAnimation.Pose at(CosmeticAnimation.Profile profile,double time,float movement,boolean flying,boolean reduced) {
        var pose=new CosmeticAnimation.Pose();CosmeticAnimation.sample(profile,time,movement,flying,reduced,pose);return pose;
    }
    private static float[] values(CosmeticAnimation.Pose p) {
        return new float[]{p.rootY,p.rootPitch,p.rootYaw,p.rootRoll,p.wingPitch,p.wingYaw,p.wingRoll,
                p.tipPitch,p.tipYaw,p.tipRoll,p.movingPitch,p.movingYaw,p.movingRoll,p.movingScaleY,p.movingTipPitch,p.movingTipRoll};
    }
    @Test void usesLogicalTimeAndHasExactlyTwelveAnimatedModels() {
        assertEquals(2.525,CosmeticAnimation.time(50.5),1e-12);
        assertEquals(0,CosmeticAnimation.time(Double.NaN));
        assertEquals(0,CosmeticAnimation.time(Double.POSITIVE_INFINITY));
        assertEquals(12,CosmeticCatalog.all().stream().filter(item->CosmeticAnimation.profile(item.id())!=CosmeticAnimation.Profile.STATIC).count());
        for(var item:CosmeticCatalog.items(CosmeticCatalog.Slot.CAPE))assertEquals(CosmeticAnimation.Profile.STATIC,CosmeticAnimation.profile(item.id()));
        for(String id:new String[]{"crown","cat_ears","top_hat","horns","headphones","explorer_pack","quiver","crossed_blades","satchel","turtle_shell"})
            assertEquals(CosmeticAnimation.Profile.STATIC,CosmeticAnimation.profile(id),id);
    }
    @Test void identicalTimestampProducesIdenticalPoseAfterDifferentFrameSchedules() {
        for(var profile:CosmeticAnimation.Profile.values()) {
            float[] expected=values(at(profile,7.125,.6f,true,false));
            for(int fps:new int[]{20,30,60,144,260}) {
                var reused=new CosmeticAnimation.Pose();
                for(int frame=0;frame<fps;frame++)CosmeticAnimation.sample(profile,frame/(double)fps,.6f,true,false,reused);
                CosmeticAnimation.sample(profile,7.125,.6f,true,false,reused);
                assertArrayEquals(expected,values(reused),0,profile+" / "+fps);
            }
        }
    }
    @Test void sixWingsHaveDistinctSmoothArticulatedMotion() {
        Set<String> trajectories=new HashSet<>();
        for(String id:new String[]{"feather","dragon","butterfly","mechanical","crystal_wings","phoenix"}) {
            var profile=CosmeticAnimation.profile(id);var a=at(profile,.35,0,false,false);var b=at(profile,.85,0,false,false);
            assertNotEquals(a.wingYaw,b.wingYaw,id);assertNotEquals(a.tipYaw,b.tipYaw,id);
            assertTrue(trajectories.add(java.util.Arrays.toString(values(a))+java.util.Arrays.toString(values(b))),id);
            float[] before=values(at(profile,1.234,.4f,false,false)),after=values(at(profile,1.23401,.4f,false,false));
            for(int i=0;i<before.length;i++)assertTrue(Math.abs(before[i]-after[i])<.001f,id+" / "+i);
        }
    }
    @Test void wingCyclesJoinContinuouslyAndMovementIsBounded() {
        String[] ids={"feather","dragon","butterfly","mechanical","crystal_wings","phoenix"};
        double[] periods={3.4,4.3,2.1,5.2,6.8,2.8};
        for(int i=0;i<ids.length;i++) {
            var profile=CosmeticAnimation.profile(ids[i]);
            assertArrayEquals(values(at(profile,0,.5f,true,false)),values(at(profile,periods[i],.5f,true,false)),.00001f,ids[i]);
            assertArrayEquals(values(at(profile,periods[i]-.00001,.5f,true,false)),values(at(profile,periods[i]+.00001,.5f,true,false)),.0001f,ids[i]);
            assertArrayEquals(values(at(profile,.4,1,true,false)),values(at(profile,.4,100,true,false)),0,ids[i]);
        }
    }
    @Test void reducedMotionHasOneStableRestPoseAndSamplingClearsPreviousTransforms() {
        float[] rest=values(at(CosmeticAnimation.Profile.STATIC,0,0,false,false));
        var reused=at(CosmeticAnimation.Profile.HALO,3,.5f,true,false);
        for(var profile:CosmeticAnimation.Profile.values()) {
            CosmeticAnimation.sample(profile,99,.8f,true,true,reused);
            assertArrayEquals(rest,values(reused),0,profile.name());
        }
        CosmeticAnimation.sample(CosmeticAnimation.Profile.STATIC,10,1,true,false,reused);
        assertArrayEquals(rest,values(reused),0);
    }
    @Test void everySampleRemainsFiniteAcrossLongAndInvalidInputs() {
        for(var profile:CosmeticAnimation.Profile.values())for(double time:new double[]{-1e12,-.001,0,.5,1e12,Double.MAX_VALUE,Double.NaN,Double.POSITIVE_INFINITY})
            for(float movement:new float[]{-100,0,1,Float.NaN,Float.POSITIVE_INFINITY}) {
                var p=at(profile,time,movement,true,false);
                for(float value:values(p))assertTrue(Float.isFinite(value),profile+" / "+time);
                assertTrue(Math.abs(p.rootY)<=.33f);assertTrue(Math.abs(p.wingYaw)<1);
                assertTrue(Math.abs(p.tipYaw)<1);
                float scaleLimit=profile==CosmeticAnimation.Profile.JETPACK?.151f:.1f;
                assertTrue(Math.abs(p.movingScaleY-1)<scaleLimit);
            }
    }
    @Test void jetpackIdleExhaustTravelsVisiblyWithoutMovingTheTank() {
        var profile=CosmeticAnimation.Profile.JETPACK;
        var longPose=at(profile,.55,0,false,false);
        var shortPose=at(profile,1.65,0,false,false);
        // The two six-pixel exhaust solids must travel at least 0.8 model pixels peak to peak.
        assertTrue((longPose.movingScaleY-shortPose.movingScaleY)*6>.8f);
        for(double time:new double[]{0,.55,1.65,2.2}) {
            var pose=at(profile,time,0,false,false);
            assertEquals(0,pose.rootY);assertEquals(0,pose.rootPitch);assertEquals(0,pose.rootYaw);assertEquals(0,pose.rootRoll);
            assertEquals(1,at(profile,time,1,true,true).movingScaleY);
        }
        assertArrayEquals(values(at(profile,0,.5f,true,false)),values(at(profile,2.2,.5f,true,false)),.00001f);
        assertArrayEquals(values(at(profile,2.2-.00001,.5f,true,false)),values(at(profile,2.2+.00001,.5f,true,false)),.0001f);
    }
    @Test void decorationSupportsStayRigidAndOnlyNamedPartsMove() {
        for(String id:new String[]{"antennae","crystal","jetpack","clockwork","banner"}) {
            var boxes=CosmeticGeometry.boxes(id);
            assertTrue(boxes.stream().anyMatch(box->box.part()==CosmeticGeometry.Part.FIXED),id);
            assertTrue(boxes.stream().anyMatch(box->box.part()==CosmeticGeometry.Part.MOVING),id);
        }
        assertTrue(CosmeticGeometry.boxes("banner").stream().anyMatch(box->box.part()==CosmeticGeometry.Part.MOVING_TIP));
        assertEquals(5,CosmeticGeometry.movingTipY("banner"));
        for(var profile:new CosmeticAnimation.Profile[]{CosmeticAnimation.Profile.ANTENNAE,CosmeticAnimation.Profile.CRYSTAL,
                CosmeticAnimation.Profile.JETPACK,CosmeticAnimation.Profile.CLOCKWORK,CosmeticAnimation.Profile.BANNER}) {
            var pose=at(profile,.75,.5f,true,false);
            assertEquals(0,pose.rootY);assertEquals(0,pose.rootYaw);assertEquals(0,pose.rootPitch);assertEquals(0,pose.rootRoll);
        }
        for(String id:new String[]{"feather","dragon","butterfly","mechanical","crystal_wings","phoenix"}) {
            var boxes=CosmeticGeometry.boxes(id);
            for(var part:new CosmeticGeometry.Part[]{CosmeticGeometry.Part.LEFT_WING,CosmeticGeometry.Part.RIGHT_WING,
                    CosmeticGeometry.Part.LEFT_TIP,CosmeticGeometry.Part.RIGHT_TIP})assertTrue(boxes.stream().anyMatch(box->box.part()==part),id+" / "+part);
            for(int i=0;i<boxes.size();i+=2) {
                var left=boxes.get(i);var right=boxes.get(i+1);
                assertEquals(-left.x()-left.width(),right.x(),0,id);assertEquals(left.y(),right.y());assertEquals(left.z(),right.z());
                assertEquals(left.part()==CosmeticGeometry.Part.LEFT_TIP?CosmeticGeometry.Part.RIGHT_TIP:CosmeticGeometry.Part.RIGHT_WING,right.part(),id);
            }
        }
    }
}
