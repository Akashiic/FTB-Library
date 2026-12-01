package dev.ftb.mods.ftblibrary.integration.stages;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;

public interface StageProvider {
    boolean has(EntityPlayer player, String stage);

    void add(EntityPlayerMP player, String stage);

    void remove(EntityPlayerMP player, String stage);

    default void sync(EntityPlayerMP player) {
    }

    String getName();
}
