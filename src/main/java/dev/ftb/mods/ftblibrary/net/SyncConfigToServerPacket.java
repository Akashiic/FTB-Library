package dev.ftb.mods.ftblibrary.net;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.config.manager.ConfigManager;
import dev.ftb.mods.ftblibrary.config.serializer.Json5ConfigSerializer;
import dev.ftb.mods.ftblibrary.config.value.Config;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.modern.server.ServerCompat;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;
import dev.ftb.mods.ftblibrary.platform.network.Server2PlayNetworking;

public record SyncConfigToServerPacket(String configName, String config) implements CustomPacketPayload {

    public static final Type<SyncConfigToServerPacket> TYPE = new Type<>(FTBLibrary.id("sync_config_to_server_packet"));

    public static final StreamCodec<FriendlyByteBuf, SyncConfigToServerPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        SyncConfigToServerPacket::configName,
        ByteBufCodecs.STRING_UTF8,
        SyncConfigToServerPacket::config,
        SyncConfigToServerPacket::new);

    public static SyncConfigToServerPacket create(Config config) {
        return new SyncConfigToServerPacket(
            config.getKey(),
            Json5ConfigSerializer.serialize(config)
                .toString());
    }

    @Override
    public Type<SyncConfigToServerPacket> type() {
        return TYPE;
    }

    public static void handle(SyncConfigToServerPacket message, PacketContext context) {
        if (context.player() instanceof EntityPlayerMP sp
            && ServerCompat.hasPermission(sp, ServerCompat.LEVEL_OWNERS)) {
            context.enqueue(() -> {
                MinecraftServer server = ServerCompat.server();

                ConfigManager.getInstance()
                    .syncFromClient(
                        message.configName,
                        message.config,
                        sp.getGameProfile()
                            .getName());

                // send the updated config to all other players
                for (EntityPlayerMP player : ServerCompat.players(server)) {
                    if (!sp.getUniqueID()
                        .equals(player.getUniqueID())) {
                        Server2PlayNetworking
                            .send(player, new SyncConfigFromServerPacket(message.configName, message.config));
                    }
                }
            });
        }
    }
}
