package dev.ftb.mods.ftblibrary.platform.network;

import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.Platform;

public class Play2ServerNetworking {

    public static void send(CustomPacketPayload payload) {
        Platform.get()
            .networking()
            .sendToServer(payload);
    }
}
