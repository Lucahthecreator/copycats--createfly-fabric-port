package com.copycatsplus.copycats.utility;

import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Inventory return API for Minecraft 26.3. */
public final class CopycatInventoryCompat {
    private CopycatInventoryCompat() {
    }

    public static void returnItem(Player player, ItemStack stack) {
        returnItem(player.getInventory(), stack);
    }

    public static void returnItem(Inventory inventory, ItemStack stack) {
        inventory.placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }
}
