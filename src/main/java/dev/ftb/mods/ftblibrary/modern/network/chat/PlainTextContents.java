package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.Optional;

/** The modern {@code PlainTextContents} (MC 26.1): literal text. {@link #EMPTY} is the one empty instance. */
public interface PlainTextContents extends ComponentContents {

    PlainTextContents EMPTY = new PlainTextContents() {

        @Override
        public String text() {
            return "";
        }

        @Override
        public String toString() {
            return "empty";
        }
    };

    String text();

    static PlainTextContents create(String text) {
        return text.isEmpty() ? EMPTY : new LiteralContents(text);
    }

    record LiteralContents(String text) implements PlainTextContents {

        @Override
        public <T> Optional<T> visit(FormattedText.ContentConsumer<T> output) {
            return output.accept(text);
        }

        @Override
        public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, Style style) {
            return output.accept(style, text);
        }

        @Override
        public String toString() {
            return "literal{" + text + "}";
        }
    }
}
