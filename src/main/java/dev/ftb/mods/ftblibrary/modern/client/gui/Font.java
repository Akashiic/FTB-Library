package dev.ftb.mods.ftblibrary.modern.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import dev.ftb.mods.ftblibrary.modern.locale.Language;
import dev.ftb.mods.ftblibrary.modern.network.chat.FormattedText;
import dev.ftb.mods.ftblibrary.modern.network.chat.Style;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence.Segment;

/**
 * The modern {@code Font} (MC 26.1) over 1.7.10's {@link FontRenderer}: widths, trimming and line splitting of
 * styled text, and drawing it piece by piece (an RGB colour per piece, the styles as legacy codes).
 */
public final class Font {

    private static Font instance;

    private final FontRenderer renderer;
    private final Metrics metrics;
    private final StringSplitter splitter = new StringSplitter();
    public final int lineHeight;

    private Font(FontRenderer renderer) {
        this(renderer, new Metrics() {

            @Override
            public int charWidth(char c) {
                return renderer.getCharWidth(c);
            }

            @Override
            public int stringWidth(String s) {
                return renderer.getStringWidth(s);
            }

            @Override
            public String trim(String s, int width, boolean tail) {
                return renderer.trimStringToWidth(s, width, tail);
            }
        }, renderer.FONT_HEIGHT);
    }

    private Font(FontRenderer renderer, Metrics metrics, int lineHeight) {
        this.renderer = renderer;
        this.metrics = metrics;
        this.lineHeight = lineHeight;
    }

    /** A font that only measures (no drawing), for tests. */
    public static Font forMetrics(Metrics metrics, int lineHeight) {
        return new Font(null, metrics, lineHeight);
    }

    /** Character and string widths as 1.7.10's {@link FontRenderer} computes them. */
    public interface Metrics {

        int charWidth(char c);

        int stringWidth(String s);

        String trim(String s, int width, boolean tail);
    }

    /** The font of {@code Minecraft.fontRenderer}; re-created if the game replaces its renderer. */
    public static Font get() {
        FontRenderer current = Minecraft.getMinecraft().fontRenderer;
        if (instance == null || instance.renderer != current) {
            instance = new Font(current);
        }
        return instance;
    }

    public FontRenderer renderer() {
        return renderer;
    }

    public StringSplitter getSplitter() {
        return splitter;
    }

    // ---- widths ---------------------------------------------------------------------------------------------------

    public int width(String text) {
        return text == null || text.isEmpty() ? 0 : metrics.stringWidth(text);
    }

    public int width(FormattedText text) {
        int[] width = { 0 };
        text.visit((style, string) -> {
            width[0] += segmentWidth(string, style);
            return Optional.empty();
        }, Style.EMPTY);
        return width[0];
    }

    public int width(FormattedCharSequence text) {
        int width = 0;
        for (Segment segment : text.segments()) {
            width += segmentWidth(segment.text(), segment.style());
        }
        return width;
    }

    private int segmentWidth(String text, Style style) {
        return text.isEmpty() ? 0 : metrics.stringWidth(style.legacyStyleCodes() + text);
    }

    /** Width of one character as {@link FontRenderer#getStringWidth} counts it (bold adds one pixel). */
    private int charWidth(char c, boolean bold) {
        int w = metrics.charWidth(c);
        return w > 0 && bold ? w + 1 : Math.max(w, 0);
    }

    // ---- trimming -------------------------------------------------------------------------------------------------

    public String plainSubstrByWidth(String text, int width, boolean tail) {
        return text.isEmpty() || width <= 0 ? "" : metrics.trim(text, width, tail);
    }

    public String plainSubstrByWidth(String text, int width) {
        return plainSubstrByWidth(text, width, false);
    }

    /** The styled text cut at {@code width} pixels. */
    public FormattedText substrByWidth(FormattedText text, int width) {
        List<FormattedText> parts = new ArrayList<>();
        int[] remaining = { width };
        text.visit((style, string) -> {
            int cut = fitChars(string, style, remaining[0]);
            if (cut > 0) {
                parts.add(FormattedText.of(string.substring(0, cut), style));
                remaining[0] -= segmentWidth(string.substring(0, cut), style);
            }
            return cut < string.length() ? FormattedText.STOP_ITERATION : Optional.empty();
        }, Style.EMPTY);
        return FormattedText.composite(parts);
    }

    /** How many characters of {@code text} fit in {@code width}; legacy "§x" codes take no space. */
    private int fitChars(String text, Style style, int width) {
        boolean bold = style.isBold();
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '§' && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(i + 1));
                if (code == 'l') {
                    bold = true;
                } else if (code == 'r' || (code >= '0' && code <= '9') || (code >= 'a' && code <= 'f')) {
                    bold = style.isBold() && code != 'r';
                }
                i++;
                continue;
            }
            used += charWidth(c, bold);
            if (used > width) {
                return i;
            }
        }
        return text.length();
    }

    // ---- splitting ------------------------------------------------------------------------------------------------

    public List<FormattedCharSequence> split(FormattedText text, int width) {
        return Language.getInstance()
            .getVisualOrder(splitter.splitLines(text, width, Style.EMPTY));
    }

    /** Word wrapping over styled pieces, breaking at spaces when it can and at explicit line breaks. */
    public final class StringSplitter {

        public List<FormattedText> splitLines(FormattedText text, int width, Style style) {
            List<List<Segment>> lines = new ArrayList<>();
            List<Segment> pieces = new ArrayList<>();
            text.visit((s, string) -> {
                if (!string.isEmpty()) {
                    pieces.add(new Segment(string, s));
                }
                return Optional.empty();
            }, style);

            List<Segment> line = new ArrayList<>();
            int lineWidth = 0;
            // Last break opportunity in the current line: index of the segment and of the char after the space.
            int breakSegment = -1;
            int breakChar = -1;
            for (Segment piece : pieces) {
                String rest = piece.text();
                StringBuilder current = new StringBuilder();
                boolean bold = piece.style()
                    .isBold();
                for (int i = 0; i < rest.length(); i++) {
                    char c = rest.charAt(i);
                    if (c == '\n') {
                        flush(line, current, piece.style());
                        lines.add(line);
                        line = new ArrayList<>();
                        lineWidth = 0;
                        breakSegment = -1;
                        continue;
                    }
                    if (c == '§' && i + 1 < rest.length()) {
                        current.append(c)
                            .append(rest.charAt(i + 1));
                        i++;
                        continue;
                    }
                    int w = charWidth(c, bold);
                    if (c == ' ' && lineWidth + w > width) {
                        // A space that does not fit ends the line and is dropped.
                        flush(line, current, piece.style());
                        lines.add(line);
                        line = new ArrayList<>();
                        lineWidth = 0;
                        breakSegment = -1;
                        continue;
                    }
                    if (lineWidth + w > width && (!line.isEmpty() || current.length() > 0)) {
                        flush(line, current, piece.style());
                        List<Segment> next = new ArrayList<>();
                        if (breakSegment >= 0) {
                            // Move what follows the last space to the next line.
                            Segment at = line.get(breakSegment);
                            String head = at.text()
                                .substring(0, breakChar);
                            String tail = at.text()
                                .substring(breakChar);
                            List<Segment> moved = new ArrayList<>(line.subList(breakSegment + 1, line.size()));
                            line = new ArrayList<>(line.subList(0, breakSegment));
                            String trimmed = stripTrailingSpace(head);
                            if (!trimmed.isEmpty()) {
                                line.add(new Segment(trimmed, at.style()));
                            }
                            if (!tail.isEmpty()) {
                                next.add(new Segment(tail, at.style()));
                            }
                            next.addAll(moved);
                        }
                        lines.add(line);
                        line = next;
                        lineWidth = widthOf(line);
                        breakSegment = -1;
                    }
                    if (c == ' ') {
                        // The break goes after this space, which is flushed with the text before it.
                        current.append(c);
                        lineWidth += w;
                        flush(line, current, piece.style());
                        breakSegment = line.size() - 1;
                        breakChar = line.get(breakSegment)
                            .text()
                            .length();
                        continue;
                    }
                    current.append(c);
                    lineWidth += w;
                }
                flush(line, current, piece.style());
            }
            if (!line.isEmpty() || lines.isEmpty()) {
                lines.add(line);
            }

            List<FormattedText> result = new ArrayList<>(lines.size());
            for (List<Segment> l : lines) {
                List<FormattedText> parts = new ArrayList<>(l.size());
                for (Segment s : l) {
                    parts.add(FormattedText.of(s.text(), s.style()));
                }
                result.add(FormattedText.composite(parts));
            }
            return result;
        }

        private void flush(List<Segment> line, StringBuilder current, Style style) {
            if (current.length() > 0) {
                line.add(new Segment(current.toString(), style));
                current.setLength(0);
            }
        }

        private int widthOf(List<Segment> line) {
            int w = 0;
            for (Segment s : line) {
                w += segmentWidth(s.text(), s.style());
            }
            return w;
        }

        private String stripTrailingSpace(String s) {
            int end = s.length();
            while (end > 0 && s.charAt(end - 1) == ' ') {
                end--;
            }
            return s.substring(0, end);
        }
    }

    // ---- drawing --------------------------------------------------------------------------------------------------

    /** Draws a line of styled pieces; {@code argb} is the colour of pieces without their own. Returns the end x. */
    public int draw(FormattedCharSequence text, int x, int y, int argb, boolean shadow) {
        int alpha = argb & 0xFF000000;
        for (Segment segment : text.segments()) {
            Style style = segment.style();
            int color = style.getColor() != null ? (style.getColor()
                .getValue() | alpha) : argb;
            String s = style.legacyStyleCodes() + segment.text();
            renderer.drawString(s, x, y, color, shadow);
            x += renderer.getStringWidth(s);
        }
        return x;
    }

    public int draw(String text, int x, int y, int argb, boolean shadow) {
        renderer.drawString(text, x, y, argb, shadow);
        return x + renderer.getStringWidth(text);
    }
}
