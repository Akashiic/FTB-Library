package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.List;
import java.util.Optional;

/** The modern {@code FormattedText} (MC 26.1): text that can be visited piece by piece with its style. */
public interface FormattedText {

    /** Returned by a visitor to stop the visit. */
    Optional<Object> STOP_ITERATION = Optional.of(Unit.INSTANCE);

    FormattedText EMPTY = new FormattedText() {

        @Override
        public <T> Optional<T> visit(ContentConsumer<T> output) {
            return Optional.empty();
        }

        @Override
        public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
            return Optional.empty();
        }
    };

    <T> Optional<T> visit(ContentConsumer<T> output);

    <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle);

    static FormattedText of(String text) {
        return new FormattedText() {

            @Override
            public <T> Optional<T> visit(ContentConsumer<T> output) {
                return output.accept(text);
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
                return output.accept(parentStyle, text);
            }
        };
    }

    static FormattedText of(String text, Style style) {
        return new FormattedText() {

            @Override
            public <T> Optional<T> visit(ContentConsumer<T> output) {
                return output.accept(text);
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
                return output.accept(style.applyTo(parentStyle), text);
            }
        };
    }

    static FormattedText composite(FormattedText... parts) {
        return composite(List.of(parts));
    }

    static FormattedText composite(List<? extends FormattedText> parts) {
        return new FormattedText() {

            @Override
            public <T> Optional<T> visit(ContentConsumer<T> output) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visit(output);
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visit(output, parentStyle);
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }
        };
    }

    default String getString() {
        StringBuilder sb = new StringBuilder();
        visit(text -> {
            sb.append(text);
            return Optional.empty();
        });
        return sb.toString();
    }

    @FunctionalInterface
    interface ContentConsumer<T> {

        Optional<T> accept(String text);
    }

    @FunctionalInterface
    interface StyledContentConsumer<T> {

        Optional<T> accept(Style style, String text);
    }

    /** DataFixerUpper's {@code Unit} would do, but FormattedText must not depend on it. */
    enum Unit {
        INSTANCE
    }
}
