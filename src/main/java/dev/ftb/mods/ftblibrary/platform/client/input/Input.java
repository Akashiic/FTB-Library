package dev.ftb.mods.ftblibrary.platform.client.input;

import dev.ftb.mods.ftblibrary.modern.client.KeyMapping;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;

public interface Input {

    /** Registers key mappings with the game (1.7.10's {@code ClientRegistry.registerKeyBinding}). */
    void registerKeyMapping(String modId, KeyMapping... keyMappings);

    KeyMapping createKeyMapping(KeyMappingConfig config);

    Component getKeyMappingDisplayName(net.minecraft.client.settings.KeyBinding keyMapping);

    /** 1.7.10 key bindings have no modifiers: a match is the same key code. */
    boolean matches(KeyMapping mapping, int keyCode);
}
