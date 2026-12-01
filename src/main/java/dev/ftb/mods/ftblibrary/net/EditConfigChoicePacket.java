package dev.ftb.mods.ftblibrary.net;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.client.config.gui.ChooseConfigScreen;
import dev.ftb.mods.ftblibrary.config.manager.ConfigManagerClient;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.ComponentSerialization;
import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;

public record EditConfigChoicePacket(ConfigType configType, String clientConfig, String serverConfig, Component title)
    implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<EditConfigChoicePacket> TYPE = new CustomPacketPayload.Type<>(
        FTBLibrary.id("edit_config_choice_packet"));

    public static final StreamCodec<FriendlyByteBuf, EditConfigChoicePacket> STREAM_CODEC = StreamCodec.composite(
        NetworkHelper.enumStreamCodec(ConfigType.class),
        EditConfigChoicePacket::configType,
        ByteBufCodecs.STRING_UTF8,
        EditConfigChoicePacket::clientConfig,
        ByteBufCodecs.STRING_UTF8,
        EditConfigChoicePacket::serverConfig,
        ComponentSerialization.STREAM_CODEC,
        EditConfigChoicePacket::title,
        EditConfigChoicePacket::new);

    @Override
    public CustomPacketPayload.Type<EditConfigChoicePacket> type() {
        return TYPE;
    }

    public static EditConfigChoicePacket choose(String clientConfig, String serverConfig, Component title) {
        return new EditConfigChoicePacket(ConfigType.CHOOSE, clientConfig, serverConfig, title);
    }

    public static EditConfigChoicePacket client(String clientConfig) {
        return new EditConfigChoicePacket(ConfigType.CLIENT, clientConfig, "", Component.empty());
    }

    public static EditConfigChoicePacket server(String serverConfig) {
        return new EditConfigChoicePacket(ConfigType.SERVER, "", serverConfig, Component.empty());
    }

    public static void handle(EditConfigChoicePacket message, PacketContext context) {
        switch (message.configType) {
            case CLIENT -> ConfigManagerClient.editConfig(message.clientConfig);
            // 1.7.10 clients do not know their permission level: the server sends SERVER and CHOOSE only to
            // players allowed to edit server configs, and checks again when the edit comes back.
            case SERVER -> ConfigManagerClient.editConfig(message.serverConfig());
            case CHOOSE -> ChooseConfigScreen.open(message);
        }
    }

    public enum ConfigType {
        CLIENT,
        SERVER,
        CHOOSE
    }
}
