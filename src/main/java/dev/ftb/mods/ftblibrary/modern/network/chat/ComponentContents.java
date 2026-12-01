package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.Optional;

/** The modern {@code ComponentContents} (MC 26.1): what a component holds besides its style and siblings. */
public interface ComponentContents {

    default <T> Optional<T> visit(FormattedText.ContentConsumer<T> output) {
        return Optional.empty();
    }

    default <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, Style style) {
        return Optional.empty();
    }
}
