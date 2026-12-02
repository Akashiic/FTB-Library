package dev.ftb.mods.ftblibrary.platform.network;

import net.minecraft.entity.player.EntityPlayerMP;

import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;

public interface Networking {

    void sendToPlayer(EntityPlayerMP player, CustomPacketPayload payload);

    void sendToServer(CustomPacketPayload payload);

    NetworkRegistry registry();
}
