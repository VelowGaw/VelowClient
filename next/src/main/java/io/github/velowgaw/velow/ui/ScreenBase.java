package io.github.velowgaw.velow.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class ScreenBase extends Screen {
    protected final Minecraft client = Minecraft.getInstance();
    ScreenBase(Component title) { super(title); }
    protected static boolean shiftDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
    }
    protected boolean wheel(double x,double y,double amount) { return false; }
    protected boolean type(int codepoint) { return false; }
    protected boolean searchKey(int key) { return false; }
    protected boolean drag(double x,double y,int button) { return false; }
    protected boolean release(double x,double y,int button) { return false; }
    protected static int logicalButton(int button) {
        return button==InputConstants.MOUSE_BUTTON_LEFT?0:button==InputConstants.MOUSE_BUTTON_RIGHT?1:-1;
    }
    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e,double dx,double dy) { return drag(e.x(),e.y(),logicalButton(e.button())) || super.mouseDragged(e,dx,dy); }
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) { return release(e.x(),e.y(),logicalButton(e.button())) || super.mouseReleased(e); }
    @Override public boolean charTyped(net.minecraft.client.input.CharacterEvent event) { return type(event.codepoint()) || super.charTyped(event); }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        // Shared editors use a tiny logical key set; never pass SDL scancodes as GLFW codes.
        int key = switch (event.key()) {
            case InputConstants.KEY_ESCAPE -> 256;
            case InputConstants.KEY_RETURN -> 257;
            case InputConstants.KEY_BACKSPACE -> 259;
            case InputConstants.KEY_NUMPADENTER -> 335;
            default -> -1;
        };
        return searchKey(key) || super.keyPressed(event);
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical) { return wheel(x,y,vertical); }
}
