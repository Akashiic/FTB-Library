package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.locale.Language;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

/** The modern {@code MutableComponent} (MC 26.1). */
public class MutableComponent implements Component {

    private final ComponentContents contents;
    private final List<Component> siblings;
    private Style style;

    MutableComponent(ComponentContents contents, List<Component> siblings, Style style) {
        this.contents = contents;
        this.siblings = siblings;
        this.style = style;
    }

    public static MutableComponent create(ComponentContents contents) {
        return new MutableComponent(contents, new ArrayList<>(), Style.EMPTY);
    }

    @Override
    public ComponentContents getContents() {
        return contents;
    }

    @Override
    public List<Component> getSiblings() {
        return siblings;
    }

    @Override
    public Style getStyle() {
        return style;
    }

    public MutableComponent setStyle(Style style) {
        this.style = style;
        return this;
    }

    public final MutableComponent append(String text) {
        return text.isEmpty() ? this : append(Component.literal(text));
    }

    public MutableComponent append(Component component) {
        siblings.add(component);
        return this;
    }

    public MutableComponent withStyle(UnaryOperator<Style> updater) {
        return setStyle(updater.apply(getStyle()));
    }

    public MutableComponent withStyle(Style patch) {
        return setStyle(patch.applyTo(getStyle()));
    }

    public MutableComponent withStyle(ChatFormatting... formats) {
        return setStyle(getStyle().applyFormats(formats));
    }

    public MutableComponent withStyle(ChatFormatting format) {
        return setStyle(getStyle().applyFormat(format));
    }

    public MutableComponent withColor(int rgb) {
        return setStyle(getStyle().withColor(rgb));
    }

    public MutableComponent withoutShadow() {
        return setStyle(getStyle().withoutShadow());
    }

    @Override
    public FormattedCharSequence getVisualOrderText() {
        return Language.getInstance()
            .getVisualOrder(this);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof MutableComponent other && contents.equals(other.contents)
            && style.equals(other.style)
            && siblings.equals(other.siblings));
    }

    @Override
    public int hashCode() {
        return Objects.hash(contents, style, siblings);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(contents.toString());
        boolean hasStyle = !style.isEmpty();
        boolean hasSiblings = !siblings.isEmpty();
        if (hasStyle || hasSiblings) {
            sb.append('[');
            if (hasStyle) {
                sb.append("style=")
                    .append(style);
                if (hasSiblings) {
                    sb.append(", ");
                }
            }
            if (hasSiblings) {
                sb.append("siblings=")
                    .append(siblings);
            }
            sb.append(']');
        }
        return sb.toString();
    }
}
