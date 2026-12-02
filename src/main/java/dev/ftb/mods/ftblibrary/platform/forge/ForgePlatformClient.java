package dev.ftb.mods.ftblibrary.platform.forge;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.client.registry.ClientRegistry;
import dev.ftb.mods.ftblibrary.modern.client.KeyMapping;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.Platform;
import dev.ftb.mods.ftblibrary.platform.client.PlatformClient;
import dev.ftb.mods.ftblibrary.platform.client.input.Input;
import dev.ftb.mods.ftblibrary.platform.client.input.KeyMappingConfig;

/** The Forge 1.7.10 client side of upstream's loader abstraction. Only loaded on the client. */
public final class ForgePlatformClient implements PlatformClient, Input {

    public static final ForgePlatformClient INSTANCE = new ForgePlatformClient();

    private ForgePlatformClient() {}

    @Override
    public Input input() {
        return this;
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        Platform.get()
            .networking()
            .sendToServer(payload);
    }

    @Override
    public void addResourcePackReloadListeners(String modId,
        Map<ResourceLocation, IResourceManagerReloadListener> listeners) {
        IReloadableResourceManager manager = (IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager();
        listeners.values()
            .forEach(manager::registerReloadListener);
    }

    @Override
    public void registerKeyMapping(String modId, KeyMapping... keyMappings) {
        if (keyMappings.length == 0) {
            throw new IllegalArgumentException("no key mappings to register for " + modId);
        }
        for (KeyMapping mapping : keyMappings) {
            ClientRegistry.registerKeyBinding(mapping);
        }
    }

    @Override
    public KeyMapping createKeyMapping(KeyMappingConfig config) {
        return new KeyMapping(config.translationKey(), config.effectiveCode(), config.category());
    }

    @Override
    public Component getKeyMappingDisplayName(net.minecraft.client.settings.KeyBinding keyMapping) {
        return Component.literal(GameSettings.getKeyDisplayString(keyMapping.getKeyCode()));
    }

    @Override
    public boolean matches(KeyMapping mapping, int keyCode) {
        return mapping.matches(keyCode);
    }
}
