package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.brigadier.Message;

import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

/**
 * The modern {@code Component} (MC 26.1) for 1.7.10: contents (literal or translatable), a {@link Style} and
 * siblings. GUIs draw it piece by piece (RGB colours included); {@link VanillaComponents} turns it into 1.7.10's
 * {@code IChatComponent} for chat and the vanilla network.
 */
public interface Component extends Message, FormattedText {

    Style getStyle();

    ComponentContents getContents();

    List<Component> getSiblings();

    @Override
    default String getString() {
        return FormattedText.super.getString();
    }

    default String getString(int maxLength) {
        StringBuilder sb = new StringBuilder();
        visit(text -> {
            int remaining = maxLength - sb.length();
            if (remaining <= 0) {
                return STOP_ITERATION;
            }
            sb.append(text.length() <= remaining ? text : text.substring(0, remaining));
            return Optional.empty();
        });
        return sb.toString();
    }

    default MutableComponent plainCopy() {
        return MutableComponent.create(getContents());
    }

    default MutableComponent copy() {
        return new MutableComponent(getContents(), new ArrayList<>(getSiblings()), getStyle());
    }

    FormattedCharSequence getVisualOrderText();

    @Override
    default <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
        Style style = getStyle().applyTo(parentStyle);
        Optional<T> result = getContents().visit(output, style);
        if (result.isPresent()) {
            return result;
        }
        for (Component sibling : getSiblings()) {
            Optional<T> siblingResult = sibling.visit(output, style);
            if (siblingResult.isPresent()) {
                return siblingResult;
            }
        }
        return Optional.empty();
    }

    @Override
    default <T> Optional<T> visit(ContentConsumer<T> output) {
        Optional<T> result = getContents().visit(output);
        if (result.isPresent()) {
            return result;
        }
        for (Component sibling : getSiblings()) {
            Optional<T> siblingResult = sibling.visit(output);
            if (siblingResult.isPresent()) {
                return siblingResult;
            }
        }
        return Optional.empty();
    }

    default List<Component> toFlatList() {
        return toFlatList(Style.EMPTY);
    }

    default List<Component> toFlatList(Style style) {
        List<Component> list = new ArrayList<>();
        visit((s, text) -> {
            if (!text.isEmpty()) {
                list.add(literal(text).withStyle(s));
            }
            return Optional.empty();
        }, style);
        return list;
    }

    default boolean contains(Component other) {
        if (equals(other)) {
            return true;
        }
        List<Component> flat = toFlatList();
        List<Component> otherFlat = other.toFlatList(getStyle());
        return java.util.Collections.indexOfSubList(flat, otherFlat) != -1;
    }

    static Component nullToEmpty(String text) {
        return text != null ? literal(text) : CommonComponents.EMPTY;
    }

    static MutableComponent literal(String text) {
        return MutableComponent.create(PlainTextContents.create(text));
    }

    static MutableComponent translatable(String key) {
        return MutableComponent.create(new TranslatableContents(key, null, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatable(String key, Object... args) {
        return MutableComponent.create(new TranslatableContents(key, null, args));
    }

    static MutableComponent translatableEscape(String key, Object... args) {
        Object[] escaped = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            escaped[i] = arg instanceof Component || arg instanceof Number || arg instanceof Boolean || arg == null
                ? arg
                : String.valueOf(arg);
        }
        return translatable(key, escaped);
    }

    static MutableComponent translatableWithFallback(String key, String fallback) {
        return MutableComponent.create(new TranslatableContents(key, fallback, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatableWithFallback(String key, String fallback, Object... args) {
        return MutableComponent.create(new TranslatableContents(key, fallback, args));
    }

    static MutableComponent empty() {
        return MutableComponent.create(PlainTextContents.EMPTY);
    }
}
