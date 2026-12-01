package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.net.URI;
import java.util.List;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;

/**
 * Conversion between the modern {@link Component} and 1.7.10's {@link IChatComponent}, for chat messages and
 * anything else vanilla sends. 1.7.10 chat has only the 16 legacy colours: an RGB colour becomes the nearest one.
 */
public final class VanillaComponents {

    private VanillaComponents() {}

    public static IChatComponent toVanilla(Component component) {
        if (component == null) {
            return new ChatComponentText("");
        }
        IChatComponent out;
        ComponentContents contents = component.getContents();
        if (contents instanceof PlainTextContents plain) {
            out = new ChatComponentText(plain.text());
        } else if (contents instanceof TranslatableContents translatable) {
            Object[] args = translatable.getArgs();
            Object[] converted = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                converted[i] = args[i] instanceof Component c ? toVanilla(c)
                    : args[i] == null ? "null" : args[i].toString();
            }
            out = new ChatComponentTranslation(translatable.getKey(), converted);
        } else {
            out = new ChatComponentText(
                component.getContents()
                    .toString());
        }
        out.setChatStyle(toVanilla(component.getStyle()));
        for (Component sibling : component.getSiblings()) {
            out.appendSibling(toVanilla(sibling));
        }
        return out;
    }

    public static ChatStyle toVanilla(Style style) {
        ChatStyle out = new ChatStyle();
        if (style.getColor() != null) {
            out.setColor(
                style.getColor()
                    .nearestLegacy()
                    .toVanilla());
        }
        out.setBold(style.boldRaw());
        out.setItalic(style.italicRaw());
        out.setUnderlined(style.underlinedRaw());
        out.setStrikethrough(style.strikethroughRaw());
        out.setObfuscated(style.obfuscatedRaw());
        if (style.getClickEvent() != null) {
            out.setChatClickEvent(
                style.getClickEvent()
                    .toVanilla());
        }
        if (style.getHoverEvent() != null) {
            out.setChatHoverEvent(
                style.getHoverEvent()
                    .toVanilla());
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    public static MutableComponent fromVanilla(IChatComponent vanilla) {
        MutableComponent out;
        if (vanilla instanceof ChatComponentTranslation translation) {
            Object[] args = translation.getFormatArgs();
            Object[] converted = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                converted[i] = args[i] instanceof IChatComponent c ? fromVanilla(c) : args[i];
            }
            out = Component.translatable(translation.getKey(), converted);
        } else if (vanilla instanceof ChatComponentText text) {
            out = Component.literal(text.getChatComponentText_TextValue());
        } else {
            out = Component.literal(vanilla.getUnformattedTextForChat());
        }
        out.setStyle(fromVanilla(vanilla.getChatStyle()));
        for (IChatComponent sibling : (List<IChatComponent>) vanilla.getSiblings()) {
            out.append(fromVanilla(sibling));
        }
        return out;
    }

    public static Style fromVanilla(ChatStyle vanilla) {
        if (vanilla == null || vanilla.isEmpty()) {
            return Style.EMPTY;
        }
        Style style = Style.EMPTY;
        if (vanilla.getColor() != null) {
            style = style.withColor(ChatFormatting.fromVanilla(vanilla.getColor()));
        }
        if (vanilla.getBold()) {
            style = style.withBold(true);
        }
        if (vanilla.getItalic()) {
            style = style.withItalic(true);
        }
        if (vanilla.getUnderlined()) {
            style = style.withUnderlined(true);
        }
        if (vanilla.getStrikethrough()) {
            style = style.withStrikethrough(true);
        }
        if (vanilla.getObfuscated()) {
            style = style.withObfuscated(true);
        }
        net.minecraft.event.ClickEvent click = vanilla.getChatClickEvent();
        if (click != null) {
            switch (click.getAction()) {
                case OPEN_URL:
                    try {
                        style = style.withClickEvent(new ClickEvent.OpenUrl(URI.create(click.getValue())));
                    } catch (IllegalArgumentException ignored) {}
                    break;
                case OPEN_FILE:
                    style = style.withClickEvent(new ClickEvent.OpenFile(click.getValue()));
                    break;
                case RUN_COMMAND:
                    style = style.withClickEvent(new ClickEvent.RunCommand(click.getValue()));
                    break;
                case SUGGEST_COMMAND:
                    style = style.withClickEvent(new ClickEvent.SuggestCommand(click.getValue()));
                    break;
                default:
                    break;
            }
        }
        net.minecraft.event.HoverEvent hover = vanilla.getChatHoverEvent();
        if (hover != null && hover.getAction() == net.minecraft.event.HoverEvent.Action.SHOW_TEXT) {
            style = style.withHoverEvent(new HoverEvent.ShowText(fromVanilla(hover.getValue())));
        }
        return style;
    }
}
