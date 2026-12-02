package dev.ftb.mods.ftblibrary.net;

import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;
import dev.ftb.mods.ftblibrary.sidebar.SidebarButtonManager;

public record SidebarButtonVisibilityPacket(ResourceLocation id, boolean visible) implements CustomPacketPayload {

    public static final Type<SidebarButtonVisibilityPacket> TYPE = new Type<>(
        FTBLibrary.id("sidebar_button_visibility"));

    public static final StreamCodec<FriendlyByteBuf, SidebarButtonVisibilityPacket> STREAM_CODEC = StreamCodec
        .composite(
            Identifiers.STREAM_CODEC,
            SidebarButtonVisibilityPacket::id,
            ByteBufCodecs.BOOL,
            SidebarButtonVisibilityPacket::visible,
            SidebarButtonVisibilityPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SidebarButtonVisibilityPacket packet, PacketContext ignoredPacketContext) {
        SidebarButtonManager.INSTANCE.getButton(packet.id)
            .ifPresent(button -> button.setForceHidden(!packet.visible));
    }
}
