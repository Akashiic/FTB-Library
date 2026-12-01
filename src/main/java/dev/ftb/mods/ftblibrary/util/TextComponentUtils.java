package dev.ftb.mods.ftblibrary.util;

import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.PlainTextContents;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.modern.resources.ResourceKey;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;
import dev.ftb.mods.ftblibrary.platform.Platform;

public class TextComponentUtils {

    public static Component withLinks(String message) {
        return Platform.get()
            .misc()
            .componentWithLinks(message);
    }

    public static Component hotkeyTooltip(String txt) {
        return Component.literal("[")
            .withStyle(ChatFormatting.DARK_GRAY)
            .append(
                Component.literal(txt)
                    .withStyle(ChatFormatting.GRAY))
            .append(
                Component.literal("]")
                    .withStyle(ChatFormatting.DARK_GRAY));
    }

    public static Component translatedDimension(ResourceKey<Level> key) {
        return translatedDimension(key.identifier());
    }

    public static Component translatedDimension(ResourceLocation dimId) {
        return Component.translatableWithFallback(Identifiers.toLanguageKey(dimId, "dimension"), dimId.toString());
    }

    public static boolean isComponentEmpty(Component c) {
        return c.getSiblings()
            .isEmpty() && c.getContents() == PlainTextContents.EMPTY;
    }
}
