package dev.ftb.mods.ftblibrary.modern;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import net.minecraft.util.EnumChatFormatting;

import com.mojang.serialization.Codec;

/**
 * The modern {@code ChatFormatting} (MC 26.1): the 16 colours with their RGB values and the styles. 1.7.10's
 * {@link EnumChatFormatting} has the same codes but no RGB; {@link #toVanilla()} maps back to it.
 * {@link #toString()} is the legacy "§x" code, as in both versions.
 */
public enum ChatFormatting {

    BLACK("BLACK", '0', 0, 0x000000),
    DARK_BLUE("DARK_BLUE", '1', 1, 0x0000AA),
    DARK_GREEN("DARK_GREEN", '2', 2, 0x00AA00),
    DARK_AQUA("DARK_AQUA", '3', 3, 0x00AAAA),
    DARK_RED("DARK_RED", '4', 4, 0xAA0000),
    DARK_PURPLE("DARK_PURPLE", '5', 5, 0xAA00AA),
    GOLD("GOLD", '6', 6, 0xFFAA00),
    GRAY("GRAY", '7', 7, 0xAAAAAA),
    DARK_GRAY("DARK_GRAY", '8', 8, 0x555555),
    BLUE("BLUE", '9', 9, 0x5555FF),
    GREEN("GREEN", 'a', 10, 0x55FF55),
    AQUA("AQUA", 'b', 11, 0x55FFFF),
    RED("RED", 'c', 12, 0xFF5555),
    LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13, 0xFF55FF),
    YELLOW("YELLOW", 'e', 14, 0xFFFF55),
    WHITE("WHITE", 'f', 15, 0xFFFFFF),
    OBFUSCATED("OBFUSCATED", 'k', true),
    BOLD("BOLD", 'l', true),
    STRIKETHROUGH("STRIKETHROUGH", 'm', true),
    UNDERLINE("UNDERLINE", 'n', true),
    ITALIC("ITALIC", 'o', true),
    RESET("RESET", 'r', -1, null);

    public static final char PREFIX_CODE = '§';
    public static final Codec<ChatFormatting> CODEC = Codec.STRING.xmap(name -> {
        ChatFormatting f = getByName(name);
        if (f == null) {
            throw new IllegalArgumentException("Unknown formatting: " + name);
        }
        return f;
    }, ChatFormatting::getName);
    public static final Codec<ChatFormatting> COLOR_CODEC = CODEC;

    private static final Map<String, ChatFormatting> FORMATTING_BY_NAME = Arrays.stream(values())
        .collect(Collectors.toMap(f -> cleanName(f.name), Function.identity()));
    private static final Pattern STRIP_FORMATTING_PATTERN = Pattern.compile("(?i)§[0-9A-FK-OR]");

    private final String name;
    private final char code;
    private final boolean isFormat;
    private final String toString;
    private final int id;
    private final Integer color;

    ChatFormatting(String name, char code, int id, Integer color) {
        this(name, code, false, id, color);
    }

    ChatFormatting(String name, char code, boolean isFormat) {
        this(name, code, isFormat, -1, null);
    }

    ChatFormatting(String name, char code, boolean isFormat, int id, Integer color) {
        this.name = name;
        this.code = code;
        this.isFormat = isFormat;
        this.id = id;
        this.color = color;
        this.toString = "§" + code;
    }

    private static String cleanName(String name) {
        return name.toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z]", "");
    }

    public char getChar() {
        return code;
    }

    public int getId() {
        return id;
    }

    public boolean isFormat() {
        return isFormat;
    }

    public boolean isColor() {
        return !isFormat && this != RESET;
    }

    /** RGB, or {@code null} for the styles and RESET. */
    public Integer getColor() {
        return color;
    }

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return toString;
    }

    public EnumChatFormatting toVanilla() {
        return EnumChatFormatting.valueOf(name());
    }

    public static ChatFormatting fromVanilla(EnumChatFormatting vanilla) {
        return vanilla == null ? null : valueOf(vanilla.name());
    }

    public static String stripFormatting(String string) {
        return string == null ? null
            : STRIP_FORMATTING_PATTERN.matcher(string)
                .replaceAll("");
    }

    public static ChatFormatting getByName(String name) {
        return name == null ? null : FORMATTING_BY_NAME.get(cleanName(name));
    }

    public static ChatFormatting getById(int id) {
        if (id < 0) {
            return RESET;
        }
        for (ChatFormatting f : values()) {
            if (f.getId() == id) {
                return f;
            }
        }
        return null;
    }

    public static ChatFormatting getByCode(char code) {
        char lower = Character.toLowerCase(code);
        for (ChatFormatting f : values()) {
            if (f.code == lower) {
                return f;
            }
        }
        return null;
    }

    public static Collection<String> getNames(boolean getColor, boolean getFancyStyling) {
        return Arrays.stream(values())
            .filter(f -> (!f.isColor() || getColor) && (!f.isFormat() || getFancyStyling))
            .map(ChatFormatting::getName)
            .collect(Collectors.toList());
    }
}
