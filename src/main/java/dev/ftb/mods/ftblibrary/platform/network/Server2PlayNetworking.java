package dev.ftb.mods.ftblibrary.platform.network;

import java.util.Collection;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.Platform;

public class Server2PlayNetworking {

    public static void send(EntityPlayerMP player, CustomPacketPayload payload) {
        if (Platform.get()
            .misc()
            .isFakePlayer(player)) {
            return;
        }
        Platform.get()
            .networking()
            .sendToPlayer(player, payload);
    }

    public static void send(Collection<EntityPlayerMP> players, CustomPacketPayload payload) {
        players.forEach(p -> send(p, payload));
    }

    @SuppressWarnings("unchecked")
    public static void sendToAllPlayers(MinecraftServer server, CustomPacketPayload payload) {
        for (EntityPlayerMP player : List
            .copyOf((List<EntityPlayerMP>) server.getConfigurationManager().playerEntityList)) {
            send(player, payload);
        }
    }
}
