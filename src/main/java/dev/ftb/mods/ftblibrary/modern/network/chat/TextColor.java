package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.Locale;
import java.util.Objects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;

/** The modern {@code TextColor} (MC 26.1): an RGB colour, named when it is one of the 16 legacy colours. */
public class TextColor {

    private static final String CUSTOM_COLOR_PREFIX = "#";
    public static final Codec<TextColor> CODEC = Codec.STRING.comapFlatMap(TextColor::parseColor, TextColor::serialize);

    /** Named colours added at runtime (upstream's {@code ExtendableTextColor}, e.g. {@code ftb:rainbow}). */
    private static final java.util.Map<String, TextColor> CUSTOM_COLORS = new java.util.concurrent.ConcurrentHashMap<>();

    private final int value;
    private final String name;

    protected TextColor(int value, String name) {
        this.value = value & 0xFFFFFF;
        this.name = name;
    }

    private TextColor(int value) {
        this(value, null);
    }

    public int getValue() {
        return value;
    }

    public String serialize() {
        return name != null ? name : formatValue();
    }

    public String formatValue() {
        return String.format(Locale.ROOT, "#%06X", getValue());
    }

    /** The legacy colour with this exact value, or the nearest one (used for 1.7.10 chat, which has no RGB). */
    public ChatFormatting nearestLegacy() {
        ChatFormatting best = ChatFormatting.WHITE;
        long bestDistance = Long.MAX_VALUE;
        for (ChatFormatting f : ChatFormatting.values()) {
            if (f.isColor()) {
                int c = f.getColor();
                int v = getValue();
                long dr = ((c >> 16) & 0xFF) - ((v >> 16) & 0xFF);
                long dg = ((c >> 8) & 0xFF) - ((v >> 8) & 0xFF);
                long db = (c & 0xFF) - (v & 0xFF);
                long distance = dr * dr + dg * dg + db * db;
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = f;
                }
            }
        }
        return best;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof TextColor other && value == other.value && Objects.equals(name, other.name));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, name);
    }

    @Override
    public String toString() {
        return serialize();
    }

    public static TextColor fromLegacyFormat(ChatFormatting formatting) {
        return formatting != null && formatting.isColor() ? new TextColor(formatting.getColor(), formatting.getName())
            : null;
    }

    public static TextColor fromRgb(int rgb) {
        return new TextColor(rgb);
    }

    public static void registerCustomColor(String name, TextColor color) {
        CUSTOM_COLORS.put(name, color);
    }

    public static java.util.Map<String, TextColor> customColors() {
        return CUSTOM_COLORS;
    }

    public static DataResult<TextColor> parseColor(String input) {
        TextColor custom = CUSTOM_COLORS.get(input);
        if (custom != null) {
            return DataResult.success(custom);
        }
        if (input.startsWith(CUSTOM_COLOR_PREFIX)) {
            try {
                return DataResult.success(fromRgb(Integer.parseInt(input.substring(1), 16)));
            } catch (NumberFormatException e) {
                return DataResult.error(() -> "Invalid color value: " + input);
            }
        }
        ChatFormatting formatting = ChatFormatting.getByName(input);
        if (formatting == null || !formatting.isColor()) {
            return DataResult.error(() -> "Invalid color name: " + input);
        }
        return DataResult.success(fromLegacyFormat(formatting));
    }
}
