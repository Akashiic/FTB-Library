package dev.ftb.mods.ftblibrary.net;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.client.util.ClientPermissions;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;

/**
 * Tells a client its permission level (0 to 4). Modern clients know it from vanilla; 1.7.10 clients do not, and the
 * FTB screens use it to show admin controls. The server still checks every action.
 */
public record SyncClientPermissionPacket(int level) implements CustomPacketPayload {

    public static final Type<SyncClientPermissionPacket> TYPE = new Type<>(FTBLibrary.id("sync_client_permission"));

    public static final StreamCodec<FriendlyByteBuf, SyncClientPermissionPacket> STREAM_CODEC = StreamCodec
        .composite(ByteBufCodecs.VAR_INT, SyncClientPermissionPacket::level, SyncClientPermissionPacket::new);

    @Override
    public Type<SyncClientPermissionPacket> type() {
        return TYPE;
    }

    public static void handle(SyncClientPermissionPacket message, PacketContext context) {
        ClientPermissions.setLevel(message.level);
    }
}
