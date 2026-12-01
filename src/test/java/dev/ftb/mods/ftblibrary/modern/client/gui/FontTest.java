package dev.ftb.mods.ftblibrary.modern.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.FormattedText;
import dev.ftb.mods.ftblibrary.modern.network.chat.Style;
import dev.ftb.mods.ftblibrary.modern.network.chat.TextColor;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

class FontTest {

    /** Every character is 6 pixels wide, legacy codes take none and bold adds one, as FontRenderer counts. */
    private static final Font FONT = Font.forMetrics(new Font.Metrics() {

        @Override
        public int charWidth(char c) {
            return 6;
        }

        @Override
        public int stringWidth(String s) {
            int w = 0;
            boolean bold = false;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '§' && i + 1 < s.length()) {
                    char code = s.charAt(++i);
                    bold = code == 'l' || (bold && !"0123456789abcdefr".contains(String.valueOf(code)));
                    continue;
                }
                w += 6 + (bold ? 1 : 0);
            }
            return w;
        }

        @Override
        public String trim(String s, int width, boolean tail) {
            int n = Math.min(s.length(), width / 6);
            return tail ? s.substring(s.length() - n) : s.substring(0, n);
        }
    }, 9);

    private static List<String> lines(FormattedText text, int width) {
        return FONT.getSplitter()
            .splitLines(text, width, Style.EMPTY)
            .stream()
            .map(FormattedText::getString)
            .collect(Collectors.toList());
    }

    @Test
    void wrapsAtSpaces() {
        assertEquals(List.of("hello world", "foo"), lines(Component.literal("hello world foo"), 66));
        assertEquals(List.of("hello", "world foo"), lines(Component.literal("hello world foo"), 60));
        assertEquals(List.of("hello world foo"), lines(Component.literal("hello world foo"), 200));
    }

    @Test
    void breaksLongWordsAndHonoursNewLines() {
        assertEquals(List.of("abcd", "efgh", "ij"), lines(Component.literal("abcdefghij"), 24));
        assertEquals(List.of("ab", "cd"), lines(Component.literal("ab\ncd"), 200));
    }

    @Test
    void wrapsAcrossStyledPiecesAndKeepsStyles() {
        Component text = Component.literal("red ")
            .withStyle(ChatFormatting.RED)
            .append(Component.literal("plain words"));
        List<FormattedCharSequence> split = FONT.split(text, 60);
        assertEquals(
            List.of("red plain", "words"),
            split.stream()
                .map(FormattedCharSequence::getString)
                .collect(Collectors.toList()));
        FormattedCharSequence first = split.get(0);
        assertEquals(
            TextColor.fromLegacyFormat(ChatFormatting.RED),
            first.segments()
                .get(0)
                .style()
                .getColor());
        assertEquals(
            "plain",
            first.segments()
                .get(1)
                .text());
    }

    @Test
    void widthsCountBoldAndSkipCodes() {
        assertEquals(30, FONT.width(Component.literal("abcde")));
        assertEquals(
            35,
            FONT.width(
                Component.literal("abcde")
                    .withStyle(ChatFormatting.BOLD)));
        assertEquals(12, FONT.width("§cab"));
    }

    @Test
    void substrByWidthCutsStyledText() {
        Component text = Component.literal("abc")
            .withStyle(ChatFormatting.BOLD)
            .append("defgh");
        // Bold chars are 7 wide: "abc" = 21, then "d" = 6 -> 27, "e" -> 33 > 30.
        assertEquals(
            "abcd",
            FONT.substrByWidth(text, 30)
                .getString());
    }
}
