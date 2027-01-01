package io.github.velowgaw.velow.modules;

/** Allocation-free local cosmetic poses. Time is logical game ticks, never a rendered-frame counter. */
public final class CosmeticAnimation {
    public enum Profile { STATIC, HALO, ANTENNAE, CRYSTAL, JETPACK, CLOCKWORK, BANNER,
        FEATHER, DRAGON, BUTTERFLY, MECHANICAL, CRYSTAL_WINGS, PHOENIX }
    /** Reused by one cached renderer model; never stored in or shared between queued commands. */
    public static final class Pose {
        public float rootY,rootPitch,rootYaw,rootRoll;
        public float wingPitch,wingYaw,wingRoll,tipPitch,tipYaw,tipRoll;
        public float movingPitch,movingYaw,movingRoll,movingScaleY,movingTipPitch,movingTipRoll;
        public void reset() {
            rootY=rootPitch=rootYaw=rootRoll=0;
            wingPitch=wingRoll=tipPitch=tipYaw=tipRoll=0;wingYaw=.22f;
            movingPitch=movingYaw=movingRoll=movingTipPitch=movingTipRoll=0;movingScaleY=1;
        }
    }
    // The isolated smoke mod reflects this private field for repeatable and temporal production-JAR captures.
    // No public setter, preference, system property or runtime service can replace the normal game clock.
    private static volatile double captureTime=Double.NaN;
    private static final double TAU=Math.PI*2;
    private CosmeticAnimation() {}
    public static double time(double ageInTicks) {
        double capture=captureTime;
        return Double.isFinite(capture)?capture:Double.isFinite(ageInTicks)?ageInTicks/20.0:0;
    }
    public static Profile profile(String id) {
        if(id==null)return Profile.STATIC;
        return switch(id) {
            case "halo" -> Profile.HALO;
            case "antennae" -> Profile.ANTENNAE;
            case "crystal" -> Profile.CRYSTAL;
            case "jetpack" -> Profile.JETPACK;
            case "clockwork" -> Profile.CLOCKWORK;
            case "banner" -> Profile.BANNER;
            case "feather" -> Profile.FEATHER;
            case "dragon" -> Profile.DRAGON;
            case "butterfly" -> Profile.BUTTERFLY;
            case "mechanical" -> Profile.MECHANICAL;
            case "crystal_wings" -> Profile.CRYSTAL_WINGS;
            case "phoenix" -> Profile.PHOENIX;
            default -> Profile.STATIC;
        };
    }
    /** Cycles are reduced in double precision before trigonometry, including across negative timestamps. */
    private static double phase(double seconds,double period) {
        double cycle=seconds/period;
        return (cycle-Math.floor(cycle))*TAU;
    }
    public static void sample(Profile profile,double seconds,float movement,boolean flying,boolean reducedMotion,Pose pose) {
        pose.reset();
        if(reducedMotion || profile==Profile.STATIC)return;
        if(!Double.isFinite(seconds))seconds=0;
        float motion=Float.isFinite(movement)?Math.min(1,Math.max(0,Math.abs(movement))):0;
        switch(profile) {
            case HALO -> {
                double p=phase(seconds,6.5);
                pose.rootY=(float)Math.sin(p)*.32f;
                pose.rootYaw=(float)phase(seconds,18);
                pose.rootRoll=(float)Math.sin(p+.6)*.018f;
            }
            case ANTENNAE -> {
                double p=phase(seconds,3.6);
                pose.movingPitch=(float)Math.sin(p)*(.035f+motion*.025f);
                pose.movingRoll=(float)Math.sin(p+.8)*.025f;
            }
            case CRYSTAL -> {
                double p=phase(seconds,7.2);
                pose.movingYaw=(float)phase(seconds,24);
                pose.movingPitch=(float)Math.sin(p)*.018f;
            }
            case JETPACK -> {
                double p=phase(seconds,2.2);
                // Keep the tank rigid; a sub-pixel idle pulse was invisible in real game captures.
                pose.movingPitch=(float)Math.sin(p)*(.025f+motion*.02f+(flying?.035f:0));
                pose.movingScaleY=1+(float)Math.sin(p)*(.075f+motion*.035f+(flying?.04f:0));
            }
            case CLOCKWORK -> pose.movingRoll=(float)phase(seconds,10);
            case BANNER -> {
                double p=phase(seconds,3.8);
                float strength=.035f+motion*.09f+(flying?.035f:0);
                pose.movingPitch=.025f+(float)Math.sin(p)*strength;
                pose.movingRoll=(float)Math.sin(p+.4)*strength*.25f;
                pose.movingTipPitch=(float)Math.sin(p-.7)*strength*1.35f;
                pose.movingTipRoll=(float)Math.sin(p-.3)*strength*.35f;
            }
            case FEATHER -> wings(pose,seconds,3.4,.23f,.18f,.075f,.65f,motion,flying);
            case DRAGON -> wings(pose,seconds,4.3,.30f,.24f,.055f,.9f,motion,flying);
            case BUTTERFLY -> wings(pose,seconds,2.1,.38f,.20f,.025f,.42f,motion,flying);
            case MECHANICAL -> {
                wings(pose,seconds,5.2,.17f,.31f,.025f,.6f,motion,flying);
                pose.tipYaw+=(float)Math.sin(phase(seconds,2.6))*.025f;
            }
            case CRYSTAL_WINGS -> {
                wings(pose,seconds,6.8,.12f,.11f,.035f,.8f,motion,flying);
                pose.rootY=(float)Math.sin(phase(seconds,6.8))*.15f;
            }
            case PHOENIX -> wings(pose,seconds,2.8,.29f,.29f,.095f,.7f,motion,flying);
            default -> { }
        }
    }
    private static void wings(Pose pose,double seconds,double period,float amplitude,float tip,float roll,float lag,
                              float movement,boolean flying) {
        double p=phase(seconds,period);
        float energy=.72f+movement*.28f+(flying?.18f:0);
        pose.wingYaw=.22f+(float)Math.sin(p)*amplitude*energy;
        pose.wingPitch=(float)Math.sin(p+.5)*roll*.55f;
        pose.wingRoll=(float)Math.sin(p+.3)*roll*energy;
        pose.tipYaw=(float)Math.sin(p-lag)*tip*energy;
        pose.tipPitch=(float)Math.sin(p-lag+.5)*roll*.65f;
        pose.tipRoll=(float)Math.sin(p-lag+.3)*roll*.6f;
    }
}
