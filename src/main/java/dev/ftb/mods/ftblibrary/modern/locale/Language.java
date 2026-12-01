package dev.ftb.mods.ftblibrary.modern.locale;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.util.StatCollector;

import dev.ftb.mods.ftblibrary.modern.network.chat.FormattedText;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

/**
 * The modern {@code Language} (MC 26.1) over 1.7.10's {@link StatCollector}, which follows the client's selected
 * language (the client swaps its translation table on resource reload) and the server's own on a server.
 */
public class Language {

    private static final Language INSTANCE = new Language();

    public static Language getInstance() {
        return INSTANCE;
    }

    public boolean has(String key) {
        return StatCollector.canTranslate(key);
    }

    public String getOrDefault(String key) {
        return getOrDefault(key, key);
    }

    /** 1.7.10 language files are one line per key: a literal {@code \\n} in them stands for a line break. */
    public String getOrDefault(String key, String defaultValue) {
        return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key)
            .replace("\\n", "\n") : defaultValue;
    }

    public FormattedCharSequence getVisualOrder(FormattedText text) {
        List<FormattedCharSequence.Segment> segments = new ArrayList<>();
        text.visit((style, string) -> {
            if (!string.isEmpty()) {
                segments.add(new FormattedCharSequence.Segment(string, style));
            }
            return Optional.empty();
        }, dev.ftb.mods.ftblibrary.modern.network.chat.Style.EMPTY);
        return FormattedCharSequence.of(segments);
    }

    public List<FormattedCharSequence> getVisualOrder(List<FormattedText> lines) {
        List<FormattedCharSequence> result = new ArrayList<>(lines.size());
        for (FormattedText line : lines) {
            result.add(getVisualOrder(line));
        }
        return result;
    }
}
