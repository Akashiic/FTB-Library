package dev.ftb.mods.ftblibrary.client.util;

import static dev.ftb.mods.ftblibrary.modern.network.chat.CommonComponents.ELLIPSIS;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.client.resources.I18n;

import dev.ftb.mods.ftblibrary.modern.client.gui.Font;
import dev.ftb.mods.ftblibrary.modern.network.chat.ClickEvent;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.FormattedText;
import dev.ftb.mods.ftblibrary.modern.network.chat.Style;
import dev.ftb.mods.ftblibrary.util.CustomComponentParser;
import dev.ftb.mods.ftblibrary.util.StringUtils;
import dev.ftb.mods.ftblibrary.util.TextComponentParser;

public class ClientTextComponentUtils {

    private static final List<CustomComponentParser> CUSTOM_COMPONENT_PARSERS = new ArrayList<>();
    private static final Function<String, Component> DEFAULT_STRING_TO_COMPONENT = ClientTextComponentUtils::defaultStringToComponent;

    public static void addCustomParser(CustomComponentParser function) {
        CUSTOM_COMPONENT_PARSERS.add(function);
    }

    public static Component parse(String s) {
        return TextComponentParser.parse(s, DEFAULT_STRING_TO_COMPONENT);
    }

    private static Component defaultStringToComponent(String s) {
        if (s.isEmpty()) {
            return Component.empty();
        }

        if (s.indexOf(':') != -1) {
            var map = StringUtils.splitProperties(s);

            for (var parser : CUSTOM_COMPONENT_PARSERS) {
                var c = parser.parse(s, map);

                if (c != null && c != Component.EMPTY) {
                    return c;
                }
            }

            // Not ported: inline images in text (upstream's ImageComponent), only used by FTB Quests.
            if (map.containsKey("open_url")) {
                return parse(map.get("text")).copy()
                    .withStyle(Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(URI.create(map.get("open_url")))));
            }
        }

        return parse(I18n.format(s));
    }

    public static FormattedText ellipsize(Font font, FormattedText text, int maxWidth) {
        final int strWidth = font.width(text);
        final int ellipsisWidth = font.width(ELLIPSIS);
        if (strWidth > maxWidth) {
            return ellipsisWidth >= maxWidth ? font.substrByWidth(text, maxWidth)
                : FormattedText.composite(font.substrByWidth(text, maxWidth - ellipsisWidth), ELLIPSIS);
        }
        return text;
    }

}
