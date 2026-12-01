package dev.ftb.mods.ftblibrary.modern.world;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * The modern {@code InteractionHand}, kept so that APIs written with it keep their shape. 1.7.10 players have one hand:
 * {@link #OFF_HAND} holds nothing.
 */
public enum InteractionHand {

    MAIN_HAND,
    OFF_HAND;

    /** Modern {@code player.getItemInHand(hand)}; {@code null} (1.7.10's empty stack) for the off hand. */
    public static ItemStack itemInHand(EntityPlayer player, InteractionHand hand) {
        return hand == MAIN_HAND ? player.getHeldItem() : null;
    }
}
