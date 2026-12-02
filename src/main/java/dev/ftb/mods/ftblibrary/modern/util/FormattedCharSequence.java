package dev.ftb.mods.ftblibrary.modern.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

import dev.ftb.mods.ftblibrary.modern.network.chat.Style;

/**
 * The modern {@code FormattedCharSequence} (MC 26.1), held here as the list of styled pieces of one visual line,
 * which is what 1.7.10's font renderer draws (one call per piece).
 */
public final class FormattedCharSequence {

    public static final FormattedCharSequence EMPTY = new FormattedCharSequence(Collections.emptyList());

    private final List<Segment> segments;

    private FormattedCharSequence(List<Segment> segments) {
        this.segments = segments;
    }

    public static FormattedCharSequence of(List<Segment> segments) {
        return segments.isEmpty() ? EMPTY : new FormattedCharSequence(List.copyOf(segments));
    }

    public static FormattedCharSequence forward(String text, Style style) {
        return text.isEmpty() ? EMPTY : new FormattedCharSequence(List.of(new Segment(text, style)));
    }

    public static FormattedCharSequence composite(FormattedCharSequence... parts) {
        return composite(List.of(parts));
    }

    public static FormattedCharSequence composite(List<FormattedCharSequence> parts) {
        List<Segment> all = new ArrayList<>();
        for (FormattedCharSequence part : parts) {
            all.addAll(part.segments);
        }
        return of(all);
    }

    public List<Segment> segments() {
        return segments;
    }

    public boolean isEmpty() {
        return segments.isEmpty();
    }

    public void forEach(BiConsumer<String, Style> consumer) {
        for (Segment segment : segments) {
            consumer.accept(segment.text(), segment.style());
        }
    }

    public String getString() {
        StringBuilder sb = new StringBuilder();
        for (Segment segment : segments) {
            sb.append(segment.text());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "FormattedCharSequence" + segments;
    }

    /** One piece of text with a fully resolved style. */
    public record Segment(String text, Style style) {}
}
