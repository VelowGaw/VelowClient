package io.github.velowgaw.velow.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

abstract class ScreenBase extends Screen {
    ScreenBase(Text title) { super(title); }
    protected void backdrop(DrawContext g, float delta) {
        if (client.world == null) g.fillGradient(0, 0, width, height, 0xff465993, 0xff151e39);
    }
    protected void delay(ClickableWidget widget) { widget.setTooltipDelay(550); }
    protected boolean wheel(double x, double y, double amount) { return false; }
    protected boolean type(int codepoint) { return false; }
    protected boolean searchKey(int key) { return false; }
    protected boolean drag(double x,double y,int button) { return false; }
    protected boolean release(double x,double y,int button) { return false; }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) { return drag(x,y,button) || super.mouseDragged(x,y,button,dx,dy); }
    @Override public boolean mouseReleased(double x,double y,int button) { return release(x,y,button) || super.mouseReleased(x,y,button); }
    @Override public boolean charTyped(char c, int modifiers) { return type(c) || super.charTyped(c,modifiers); }
    @Override public boolean keyPressed(int key, int scan, int modifiers) { return searchKey(key) || super.keyPressed(key,scan,modifiers); }
    @Override public boolean mouseScrolled(double x, double y, double amount) { return wheel(x, y, amount); }
}
