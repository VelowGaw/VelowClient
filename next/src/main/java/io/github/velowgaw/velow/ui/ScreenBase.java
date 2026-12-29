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
    @Override public boolean charTyped(net.minecraft.client.input.CharacterEvent event) { return type(event.codepoint()) || super.charTyped(event); }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) { return searchKey(event.key()) || super.keyPressed(event); }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical) { return wheel(x,y,vertical); }
}
