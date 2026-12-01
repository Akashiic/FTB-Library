package dev.ftb.mods.ftblibrary.net;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.client.util.OverlayMessages;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.ComponentSerialization;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;

/**
 * A message shown above the hotbar (modern {@code displayClientMessage(message, true)}, the "action bar"). 1.7.10
 * servers can't send one; its client shows such text for "now playing" records ({@code GuiIngame#func_110326_a}), which
 * is what this uses.
 */
public record OverlayMessagePacket(Component message) implements CustomPacketPayload {

    public static final Type<OverlayMessagePacket> TYPE = new Type<>(FTBLibrary.id("overlay_message"));

    public static final StreamCodec<FriendlyByteBuf, OverlayMessagePacket> STREAM_CODEC = StreamCodec.composite(
        ComponentSerialization.STREAM_CODEC.cast(),
        OverlayMessagePacket::message,
        OverlayMessagePacket::new);

    @Override
    public Type<OverlayMessagePacket> type() {
        return TYPE;
    }

    public static void handle(OverlayMessagePacket message, PacketContext context) {
        OverlayMessages.show(message.message);
    }
}
