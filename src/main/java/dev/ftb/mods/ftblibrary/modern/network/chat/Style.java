package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.Objects;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;

/**
 * The modern {@code Style} (MC 26.1): immutable; {@code null} fields inherit from the parent style
 * ({@link #applyTo}).
 */
public final class Style {

    public static final Style EMPTY = new Style(null, null, null, null, null, null, null, null, null, null);

    private final TextColor color;
    private final Integer shadowColor;
    private final Boolean bold;
    private final Boolean italic;
    private final Boolean underlined;
    private final Boolean strikethrough;
    private final Boolean obfuscated;
    private final ClickEvent clickEvent;
    private final HoverEvent hoverEvent;
    private final String insertion;

    private Style(TextColor color, Integer shadowColor, Boolean bold, Boolean italic, Boolean underlined,
        Boolean strikethrough, Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent, String insertion) {
        this.color = color;
        this.shadowColor = shadowColor;
        this.bold = bold;
        this.italic = italic;
        this.underlined = underlined;
        this.strikethrough = strikethrough;
        this.obfuscated = obfuscated;
        this.clickEvent = clickEvent;
        this.hoverEvent = hoverEvent;
        this.insertion = insertion;
    }

    public static Style create(TextColor color, Boolean bold, Boolean italic, Boolean underlined, Boolean strikethrough,
        Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent, String insertion) {
        Style style = new Style(
            color,
            null,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
        return style.equals(EMPTY) ? EMPTY : style;
    }

    public TextColor getColor() {
        return color;
    }

    public Integer getShadowColor() {
        return shadowColor;
    }

    public boolean isBold() {
        return bold == Boolean.TRUE;
    }

    public boolean isItalic() {
        return italic == Boolean.TRUE;
    }

    public boolean isUnderlined() {
        return underlined == Boolean.TRUE;
    }

    public boolean isStrikethrough() {
        return strikethrough == Boolean.TRUE;
    }

    public boolean isObfuscated() {
        return obfuscated == Boolean.TRUE;
    }

    public boolean isEmpty() {
        return this == EMPTY || equals(EMPTY);
    }

    public ClickEvent getClickEvent() {
        return clickEvent;
    }

    public HoverEvent getHoverEvent() {
        return hoverEvent;
    }

    public String getInsertion() {
        return insertion;
    }

    Boolean boldRaw() {
        return bold;
    }

    Boolean italicRaw() {
        return italic;
    }

    Boolean underlinedRaw() {
        return underlined;
    }

    Boolean strikethroughRaw() {
        return strikethrough;
    }

    Boolean obfuscatedRaw() {
        return obfuscated;
    }

    private Style with(TextColor color, Integer shadowColor, Boolean bold, Boolean italic, Boolean underlined,
        Boolean strikethrough, Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent, String insertion) {
        Style style = new Style(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
        return style.equals(EMPTY) ? EMPTY : style;
    }

    public Style withColor(TextColor color) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withColor(ChatFormatting formatting) {
        return withColor(formatting != null ? TextColor.fromLegacyFormat(formatting) : null);
    }

    public Style withColor(int rgb) {
        return withColor(TextColor.fromRgb(rgb));
    }

    public Style withShadowColor(int argb) {
        return with(
            color,
            argb,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withoutShadow() {
        return withShadowColor(0);
    }

    public Style withBold(Boolean bold) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withItalic(Boolean italic) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withUnderlined(Boolean underlined) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withStrikethrough(Boolean strikethrough) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withObfuscated(Boolean obfuscated) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withClickEvent(ClickEvent clickEvent) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withHoverEvent(HoverEvent hoverEvent) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style withInsertion(String insertion) {
        return with(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    public Style applyFormat(ChatFormatting formatting) {
        switch (formatting) {
            case OBFUSCATED:
                return withObfuscated(true);
            case BOLD:
                return withBold(true);
            case STRIKETHROUGH:
                return withStrikethrough(true);
            case UNDERLINE:
                return withUnderlined(true);
            case ITALIC:
                return withItalic(true);
            case RESET:
                return EMPTY;
            default:
                return withColor(formatting);
        }
    }

    /** A colour also clears the styles, as legacy "§" codes do. */
    public Style applyLegacyFormat(ChatFormatting formatting) {
        switch (formatting) {
            case OBFUSCATED:
            case BOLD:
            case STRIKETHROUGH:
            case UNDERLINE:
            case ITALIC:
                return applyFormat(formatting);
            case RESET:
                return EMPTY;
            default:
                return with(
                    TextColor.fromLegacyFormat(formatting),
                    shadowColor,
                    false,
                    false,
                    false,
                    false,
                    false,
                    clickEvent,
                    hoverEvent,
                    insertion);
        }
    }

    public Style applyFormats(ChatFormatting... formats) {
        Style style = this;
        for (ChatFormatting f : formats) {
            style = style.applyFormat(f);
        }
        return style;
    }

    /** This style over {@code parent}: unset fields take the parent's value. */
    public Style applyTo(Style parent) {
        if (this == EMPTY) {
            return parent;
        }
        if (parent == EMPTY) {
            return this;
        }
        return with(
            color != null ? color : parent.color,
            shadowColor != null ? shadowColor : parent.shadowColor,
            bold != null ? bold : parent.bold,
            italic != null ? italic : parent.italic,
            underlined != null ? underlined : parent.underlined,
            strikethrough != null ? strikethrough : parent.strikethrough,
            obfuscated != null ? obfuscated : parent.obfuscated,
            clickEvent != null ? clickEvent : parent.clickEvent,
            hoverEvent != null ? hoverEvent : parent.hoverEvent,
            insertion != null ? insertion : parent.insertion);
    }

    /** The legacy "§" codes for the styles (not the colour), as 1.7.10's font renderer reads them. */
    public String legacyStyleCodes() {
        StringBuilder sb = new StringBuilder();
        if (isObfuscated()) {
            sb.append(ChatFormatting.OBFUSCATED);
        }
        if (isBold()) {
            sb.append(ChatFormatting.BOLD);
        }
        if (isStrikethrough()) {
            sb.append(ChatFormatting.STRIKETHROUGH);
        }
        if (isUnderlined()) {
            sb.append(ChatFormatting.UNDERLINE);
        }
        if (isItalic()) {
            sb.append(ChatFormatting.ITALIC);
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Style s)) {
            return false;
        }
        return Objects.equals(color, s.color) && Objects.equals(shadowColor, s.shadowColor)
            && Objects.equals(bold, s.bold)
            && Objects.equals(italic, s.italic)
            && Objects.equals(underlined, s.underlined)
            && Objects.equals(strikethrough, s.strikethrough)
            && Objects.equals(obfuscated, s.obfuscated)
            && Objects.equals(clickEvent, s.clickEvent)
            && Objects.equals(hoverEvent, s.hoverEvent)
            && Objects.equals(insertion, s.insertion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            color,
            shadowColor,
            bold,
            italic,
            underlined,
            strikethrough,
            obfuscated,
            clickEvent,
            hoverEvent,
            insertion);
    }

    @Override
    public String toString() {
        return "Style{color=" + color
            + ", bold="
            + bold
            + ", italic="
            + italic
            + ", underlined="
            + underlined
            + ", strikethrough="
            + strikethrough
            + ", obfuscated="
            + obfuscated
            + ", clickEvent="
            + clickEvent
            + ", hoverEvent="
            + hoverEvent
            + ", insertion="
            + insertion
            + "}";
    }
}
