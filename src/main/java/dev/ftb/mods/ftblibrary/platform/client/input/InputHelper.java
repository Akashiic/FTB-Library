package dev.ftb.mods.ftblibrary.platform.client.input;

import dev.ftb.mods.ftblibrary.modern.client.InputConstants;
import dev.ftb.mods.ftblibrary.modern.client.KeyMapping;
import dev.ftb.mods.ftblibrary.platform.client.PlatformClient;

public class InputHelper {

    /** A key mapping with no default key. */
    public static KeyMapping createSimpleKeyMapping(String name, KeyMapping.Category category) {
        return createSimpleKeyMapping(name, category, InputConstants.UNKNOWN);
    }

    /**
     * A key mapping with a default key (an LWJGL 2 code, see {@link InputConstants}). 1.7.10 has no key modifiers: they
     * are kept in the config and ignored.
     */
    public static KeyMapping createSimpleKeyMapping(String name, KeyMapping.Category category, int keyCode,
        KeyModifier... modifiers) {
        KeyMappingConfig.Builder builder = KeyMappingConfig.builder(name, category)
            .keyboard(keyCode);
        for (KeyModifier m : modifiers) {
            builder.modifier(m);
        }
        return PlatformClient.get()
            .input()
            .createKeyMapping(builder.build());
    }
}
