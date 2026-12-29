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
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical) { return wheel(x,y,vertical); }
}
