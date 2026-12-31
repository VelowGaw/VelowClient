package io.github.velowgaw.velow.modules;

import java.util.Properties;

/** Dimensions are shared by the editor hitbox and gameplay. Press state is transient. */
public final class KeySettings {
    public static final int FORWARD=1,LEFT=2,BACK=4,RIGHT=8,ATTACK=16,USE=32,JUMP=64,SPRINT=128;
    private int size=22,gap=2,pressed=0x64b4ff,normal=0x282f3d;
    private boolean mouse=true,space=true;
    public int size(){return size;}
    public int gap(){return gap;}
    public int pressed(){return pressed;}
    public int normal(){return normal;}
    public boolean mouse(){return mouse;}
    public boolean space(){return space;}
    public void size(int value){size=(Math.max(16,Math.min(40,value))+1)/2*2;}
    public void gap(int value){gap=Math.max(0,Math.min(10,value));}
    public void pressed(int rgb){pressed=rgb&0xffffff;}
    public void normal(int rgb){normal=rgb&0xffffff;}
    public void toggleMouse(){mouse=!mouse;}
    public void toggleSpace(){space=!space;}
    public int width(){return size*3+gap*2;}
    public int height(){return size*2+gap+(mouse?size+gap:0)+(space?size/2+gap:0);}
    public int fill(boolean down){return 0xff000000|(down?pressed:normal);}
    /** Key names come from the player's controls, including rebound mouse and jump keys. */
    public static String label(String id,String localized){
        return switch(id){
            case "key.keyboard.unknown", "key.unknown" -> "–";
            case "key.mouse.left" -> "L";
            case "key.mouse.right" -> "R";
            case "key.mouse.middle" -> "M";
            case "key.keyboard.left.shift" -> "L⇧";
            case "key.keyboard.right.shift" -> "R⇧";
            case "key.keyboard.left.control" -> "LC";
            case "key.keyboard.right.control" -> "RC";
            case "key.keyboard.space" -> "SP";
            default -> {
                String name=localized.strip().toUpperCase(java.util.Locale.ROOT);
                if(name.isEmpty())yield "–";
                yield name.codePointCount(0,name.length())>5?name.substring(0,name.offsetByCodePoints(0,5)):name;
            }
        };
    }
    public int ink(boolean down){
        int c=down?pressed:normal;
        return (c>>16)*299+(c>>8&255)*587+(c&255)*114>=140000?0xff101620:0xfff5f8ff;
    }
    public void reset(){load(new Properties());}
    void load(Properties p){
        size(Modules.integer(p,"KEY_SIZE",22));gap(Modules.integer(p,"KEY_GAP",2));
        pressed(Modules.integer(p,"KEY_PRESSED",0x64b4ff));normal(Modules.integer(p,"KEY_NORMAL",0x282f3d));
        mouse=!"false".equals(p.getProperty("KEY_MOUSE"));space=!"false".equals(p.getProperty("KEY_SPACE"));
    }
    void store(Properties p){
        p.setProperty("KEY_SIZE",""+size);p.setProperty("KEY_GAP",""+gap);p.setProperty("KEY_MOUSE",""+mouse);
        p.setProperty("KEY_SPACE",""+space);p.setProperty("KEY_PRESSED",""+pressed);p.setProperty("KEY_NORMAL",""+normal);
    }
}
