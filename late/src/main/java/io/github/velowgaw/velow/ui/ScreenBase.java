package io.github.velowgaw.velow.ui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.MinecraftClient;

abstract class ScreenBase extends Screen {
    ScreenBase(Text title){super(title);}
    protected boolean wheel(double x,double y,double amount){return false;}
    protected boolean type(int c){return false;}
    protected boolean searchKey(int k){return false;}
    protected boolean drag(double x,double y,int b){return false;}
    protected boolean release(double x,double y,int b){return false;}
    protected static boolean shiftDown(){long h=MinecraftClient.getInstance().getWindow().getHandle();return InputUtil.isKeyPressed(h,340)||InputUtil.isKeyPressed(h,344);}
    @Override public boolean charTyped(CharInput e){return type(e.codepoint())||super.charTyped(e);}
    @Override public boolean keyPressed(KeyInput e){return searchKey(e.key())||super.keyPressed(e);}
    @Override public boolean mouseDragged(Click e,double dx,double dy){return drag(e.x(),e.y(),e.button())||super.mouseDragged(e,dx,dy);}
    @Override public boolean mouseReleased(Click e){return release(e.x(),e.y(),e.button())||super.mouseReleased(e);}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){return wheel(x,y,vertical);}
}
