package dev.ftb.mods.ftblibrary.platform.client.input;

import dev.ftb.mods.ftblibrary.modern.client.InputConstants;
import dev.ftb.mods.ftblibrary.modern.client.KeyMapping;

/**
 * How to build a key mapping. Codes are LWJGL 2 codes (mouse buttons negative, see {@link InputConstants}); the
 * modifier and conflict context are kept for upstream's API and ignored by 1.7.10.
 */
public record KeyMappingConfig(String id, KeyMapping.Category category, int code, KeyModifier modifier,
    Integer noModifierFallbackCode, KeyConflict conflictContext) {

    public String translationKey() {
        return "key." + category.id()
            .getResourceDomain()
            + "."
            + category.id()
                .getResourcePath()
            + "."
            + id;
    }

    /** The key used: without modifier support (always, in 1.7.10) the fallback key wins when there is one. */
    public int effectiveCode() {
        return noModifierFallbackCode != null ? noModifierFallbackCode : code;
    }

    public static Builder builder(String id, KeyMapping.Category category) {
        return new Builder(id, category);
    }

    public static class Builder {

        private final String id;
        private final KeyMapping.Category category;
        private KeyModifier modifier = KeyModifier.NONE;
        private int code = InputConstants.UNKNOWN;
        private Integer noModifierFallbackCode = null;
        private KeyConflict conflictContext = KeyConflict.EVERYWHERE;

        private Builder(String id, KeyMapping.Category category) {
            this.id = id;
            this.category = category;
        }

        public Builder shift() {
            return modifier(KeyModifier.SHIFT);
        }

        public Builder control() {
            return modifier(KeyModifier.CONTROL);
        }

        public Builder superModifier() {
            return modifier(KeyModifier.SUPER);
        }

        public Builder alt() {
            return modifier(KeyModifier.ALT);
        }

        public Builder modifier(KeyModifier modifier) {
            this.modifier = modifier;
            return this;
        }

        public Builder keyboard(int keyCode) {
            this.code = keyCode;
            return this;
        }

        /** Mouse button {@code n} (0 = left). */
        public Builder mouse(int button) {
            this.code = button - 100;
            return this;
        }

        public Builder noModifierFallbackKeyboard(int keyCode) {
            this.noModifierFallbackCode = keyCode;
            return this;
        }

        public Builder noModifierFallbackMouse(int button) {
            this.noModifierFallbackCode = button - 100;
            return this;
        }

        public Builder conflictContext(KeyConflict conflictContext) {
            this.conflictContext = conflictContext;
            return this;
        }

        public KeyMappingConfig build() {
            return new KeyMappingConfig(id, category, code, modifier, noModifierFallbackCode, conflictContext);
        }
    }
}
