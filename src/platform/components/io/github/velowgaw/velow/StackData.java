package io.github.velowgaw.velow;

import net.minecraft.item.ItemStack;

final class StackData {
    static boolean plain(ItemStack stack) { return stack.getComponentChanges().isEmpty(); }
}
