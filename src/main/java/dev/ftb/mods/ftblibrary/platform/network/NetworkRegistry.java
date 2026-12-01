package dev.ftb.mods.ftblibrary.platform.network;

import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;

/** Registers payload types with their codec and handler; both sides must register the same types. */
public interface NetworkRegistry {

    <T extends CustomPacketPayload> void serverToClient(CustomPacketPayload.Type<T> type,
        StreamCodec<? super FriendlyByteBuf, T> codec, PacketHandler<T> handler);

    <T extends CustomPacketPayload> void clientToServer(CustomPacketPayload.Type<T> type,
        StreamCodec<? super FriendlyByteBuf, T> codec, PacketHandler<T> handler);

    @FunctionalInterface
    interface PacketHandler<T> {

        void handle(T payload, PacketContext context);
    }
}
