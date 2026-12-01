package dev.ftb.mods.ftblibrary.modern.client;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;

/**
 * The modern {@code KeyMapping} (MC 26.1) as a 1.7.10 {@link KeyBinding}, with the modern method names and the
 * modern {@link Category} (translation key {@code key.category.<namespace>.<path>}).
 */
public class KeyMapping extends KeyBinding {

    private final Category category;

    public KeyMapping(String name, int keyCode, Category category) {
        super(name, keyCode, category.translationKey());
        this.category = category;
    }

    public Category getModernCategory() {
        return category;
    }

    /** True once per press, as modern {@code consumeClick()}. */
    public boolean consumeClick() {
        return isPressed();
    }

    public boolean isDown() {
        return getIsKeyPressed();
    }

    public boolean isUnbound() {
        return getKeyCode() == InputConstants.UNKNOWN;
    }

    public boolean matches(int keyCode) {
        return keyCode != InputConstants.UNKNOWN && getKeyCode() == keyCode;
    }

    public boolean matchesMouse(int button) {
        return getKeyCode() == button - 100;
    }

    public String getTranslatedKeyMessage() {
        return GameSettings.getKeyDisplayString(getKeyCode());
    }

    /** A registered key binding by its name (translation key), as modern {@code KeyMapping.get(name)}. */
    public static KeyBinding get(String name) {
        for (KeyBinding kb : net.minecraft.client.Minecraft.getMinecraft().gameSettings.keyBindings) {
            if (kb.getKeyDescription()
                .equals(name)) {
                return kb;
            }
        }
        return null;
    }

    public String getName() {
        return getKeyDescription();
    }

    public record Category(ResourceLocation id) {

        public String translationKey() {
            return "key.category." + id.getResourceDomain() + "." + id.getResourcePath();
        }
    }
}
