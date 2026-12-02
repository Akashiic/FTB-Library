package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.ftb.mods.ftblibrary.modern.locale.Language;

/**
 * The modern {@code TranslatableContents} (MC 26.1): a translation key with arguments, split into parts when visited
 * so that component arguments keep their own style.
 * <p>
 * Besides modern {@code %s} / {@code %1$s} / {@code %%}, {@code %d} and {@code %f} (common in 1.7.10 language files)
 * are read as {@code %s}.
 */
public final class TranslatableContents implements ComponentContents {

    public static final Object[] NO_ARGS = new Object[0];
    private static final FormattedText TEXT_PERCENT = FormattedText.of("%");
    private static final FormattedText TEXT_NULL = FormattedText.of("null");
    private static final Pattern FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    private final String key;
    private final String fallback;
    private final Object[] args;

    // The parts depend only on the format string: they are kept while the language returns the same one.
    private String decomposedFormat;
    private List<FormattedText> decomposedParts = List.of();

    public TranslatableContents(String key, String fallback, Object[] args) {
        this.key = key;
        this.fallback = fallback;
        this.args = args;
    }

    public String getKey() {
        return key;
    }

    public String getFallback() {
        return fallback;
    }

    public Object[] getArgs() {
        return args;
    }

    private List<FormattedText> parts() {
        Language language = Language.getInstance();
        String format = fallback != null ? language.getOrDefault(key, fallback) : language.getOrDefault(key);
        if (!format.equals(decomposedFormat)) {
            List<FormattedText> parts = new ArrayList<>();
            try {
                decomposeTemplate(format, parts);
            } catch (IllegalArgumentException e) {
                parts.clear();
                parts.add(FormattedText.of(format));
            }
            decomposedParts = parts;
            decomposedFormat = format;
        }
        return decomposedParts;
    }

    private void decomposeTemplate(String format, List<FormattedText> out) {
        Matcher matcher = FORMAT_PATTERN.matcher(format);
        int argIndex = 0;
        int pos = 0;
        while (matcher.find(pos)) {
            int start = matcher.start();
            int end = matcher.end();
            if (start > pos) {
                String text = format.substring(pos, start);
                if (text.indexOf('%') != -1) {
                    throw new IllegalArgumentException();
                }
                out.add(FormattedText.of(text));
            }
            String type = matcher.group(2);
            String full = format.substring(start, end);
            if ("%".equals(type) && "%%".equals(full)) {
                out.add(TEXT_PERCENT);
            } else if ("s".equals(type) || "d".equals(type) || "f".equals(type)) {
                String num = matcher.group(1);
                int index = num != null ? Integer.parseInt(num) - 1 : argIndex++;
                out.add(getArgument(index));
            } else {
                throw new IllegalArgumentException("Unsupported format: '" + full + "'");
            }
            pos = end;
        }
        if (pos < format.length()) {
            String rest = format.substring(pos);
            if (rest.indexOf('%') != -1) {
                throw new IllegalArgumentException();
            }
            out.add(FormattedText.of(rest));
        }
    }

    private FormattedText getArgument(int index) {
        if (index < 0 || index >= args.length) {
            throw new IllegalArgumentException("Invalid index " + index);
        }
        Object arg = args[index];
        if (arg instanceof Component component) {
            return component;
        }
        return arg == null ? TEXT_NULL : FormattedText.of(arg.toString());
    }

    @Override
    public <T> Optional<T> visit(FormattedText.ContentConsumer<T> output) {
        for (FormattedText part : parts()) {
            Optional<T> result = part.visit(output);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    @Override
    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, Style style) {
        for (FormattedText part : parts()) {
            Optional<T> result = part.visit(output, style);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof TranslatableContents other && key.equals(other.key)
            && Objects.equals(fallback, other.fallback)
            && Arrays.equals(args, other.args));
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, fallback, Arrays.hashCode(args));
    }

    @Override
    public String toString() {
        return "translation{key='" + key
            + "'"
            + (fallback != null ? ", fallback='" + fallback + "'" : "")
            + ", args="
            + Arrays.toString(args)
            + "}";
    }
}
