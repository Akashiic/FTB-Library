package dev.ftb.mods.ftblibrary.util.text;

import java.util.Map;

import dev.ftb.mods.ftblibrary.modern.network.chat.TextColor;

public class ExtendableTextColor {

    /** Kept in {@link TextColor} itself, which parses these names (upstream does it with a mixin). */
    public static Map<String, TextColor> getCustomColors() {
        return TextColor.customColors();
    }

    public static void addCustomColor(String id, TextColor color) {
        TextColor.registerCustomColor(id, color);
    }
}
