package dev.ftb.mods.ftblibrary.platform.client;

import java.util.Map;

import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.forge.ForgePlatformClient;

/** Client side of upstream's loader abstraction; one implementation here, {@link ForgePlatformClient}. */
public interface PlatformClient {

    PlatformClient INSTANCE = ForgePlatformClient.INSTANCE;

    static PlatformClient get() {
        return INSTANCE;
    }

    dev.ftb.mods.ftblibrary.platform.client.input.Input input();

    /** Send a network packet to the server. */
    void sendToServer(CustomPacketPayload payload);

    /** Resource pack reload listeners, called when the client reloads resources (1.7.10 reloads them synchronously). */
    void addResourcePackReloadListeners(String modId, Map<ResourceLocation, IResourceManagerReloadListener> listeners);

    default void addResourcePackReloadListener(String modId, ResourceLocation id,
        IResourceManagerReloadListener listener) {
        addResourcePackReloadListeners(modId, Map.of(id, listener));
    }
}
