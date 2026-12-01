package dev.ftb.mods.ftblibrary.client.gui;

import java.util.List;
import java.util.function.BiFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.item.ItemStack;

import org.jspecify.annotations.Nullable;

import dev.ftb.mods.ftblibrary.client.gui.widget.BaseScreen;
import dev.ftb.mods.ftblibrary.client.gui.widget.Widget;
import dev.ftb.mods.ftblibrary.client.icon.IconHelper;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.client.gui.Font;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.network.chat.ClickEvent;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.sounds.SoundEvent;
import dev.ftb.mods.ftblibrary.modern.util.Util;

public class GuiHelper {

    public static final BaseScreen BLANK_GUI = new BaseScreen(null) {

        @Override
        public void addWidgets() {}
    };

    private static final BiFunction<Color4I, Boolean, Color4I> BRIGHTEN = Util
        .memoize((col, outset) -> col.addBrightness(outset ? 0.15f : -0.1f));
    private static final BiFunction<Color4I, Boolean, Color4I> DARKEN = Util
        .memoize((col, outset) -> col.addBrightness(outset ? -0.1f : 0.15f));

    public static void playSound(SoundEvent event, float pitch) {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(event.location(), pitch));
    }

    public static void drawHollowRect(GuiGraphics graphics, int x, int y, int w, int h, Color4I col,
        boolean roundEdges) {
        if (w <= 1 || h <= 1 || col.isEmpty()) {
            IconHelper.renderIcon(col, graphics, x, y, w, h);
            return;
        }

        graphics.horizontalLine(x + 1, x + w - 2, y, col.rgba());
        graphics.horizontalLine(x + 1, x + w - 2, y + h - 1, col.rgba());

        if (roundEdges) {
            graphics.verticalLine(x, y, y + h - 1, col.rgba());
            graphics.verticalLine(x + w - 1, y, y + h - 1, col.rgba());
        } else {
            graphics.verticalLine(x, y - 1, y + h, col.rgba());
            graphics.verticalLine(x + w - 1, y - 1, y + h, col.rgba());
        }
    }

    public static void drawGradientRect(GuiGraphics graphics, int x, int y, int w, int h, Color4I col1, Color4I col2) {
        graphics.fillGradient(x, y, x + w, y + h, col1.rgba(), col2.rgba());
    }

    public static void drawItem(GuiGraphics graphics, ItemStack stack, boolean renderOverlay, @Nullable String text) {
        if (stack != null && stack.getItem() != null) {
            graphics.pose()
                .pushMatrix();
            graphics.pose()
                .translate(-8, -8);
            graphics.item(stack, 0, 0);
            if (renderOverlay) {
                graphics.itemDecorations(Font.get(), stack, 0, 0, text);
            }
            graphics.pose()
                .popMatrix();
        }
    }

    public static String clickEventToString(@Nullable ClickEvent event) {
        if (event == null) {
            return "";
        }

        return switch (event) {
            case ClickEvent.OpenUrl openUrl -> openUrl.uri().toString();
            case ClickEvent.ChangePage page -> String.valueOf(page.page());
            case ClickEvent.OpenFile file -> "file:" + file.path();
            case ClickEvent.RunCommand runCommand -> "command:" + runCommand.command();
            case ClickEvent.SuggestCommand suggestCommand -> "suggest_command:" + suggestCommand.command();
            default -> "";
        };
    }

    public static void addStackTooltip(ItemStack stack, List<Component> list) {
        addStackTooltip(stack, list, null);
    }

    public static void addStackTooltip(ItemStack stack, List<Component> list, @Nullable Component prefix) {
        // 1.7.10 tooltips are legacy-formatted strings; the first line already carries the rarity colour.
        Minecraft mc = Minecraft.getMinecraft();
        @SuppressWarnings("unchecked")
        List<String> tooltip = stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
        if (tooltip.isEmpty()) {
            return;
        }
        Component first = Component.literal(tooltip.get(0));
        list.add(
            prefix == null ? first
                : prefix.copy()
                    .append(first));

        for (var i = 1; i < tooltip.size(); i++) {
            list.add(
                Component.literal("")
                    .withStyle(ChatFormatting.GRAY)
                    .append(tooltip.get(i)));
        }
    }

    public static void drawBorderedPanel(GuiGraphics graphics, int x, int y, int w, int h, Color4I color,
        boolean outset) {
        w--;
        h--;

        Color4I hi = BRIGHTEN.apply(color, outset);
        Color4I lo = DARKEN.apply(color, outset);

        graphics.fill(x, y, x + w, y + h, color.rgba());
        graphics.horizontalLine(x, x + w - 1, y, hi.rgba());
        graphics.horizontalLine(x + w, x + w, y, color.rgba());
        graphics.verticalLine(x, y, y + h, hi.rgba());
        graphics.verticalLine(x, y + h, y + h, color.rgba());
        graphics.horizontalLine(x + 1, x + w, y + h, lo.rgba());
        graphics.verticalLine(x + w, y, y + h, lo.rgba());
    }

    public static int below(Widget widget, int spacing) {
        return widget.getPosY() + widget.getHeight() + spacing;
    }

    public static int rightOf(Widget widget, int spacing) {
        return widget.getPosX() + widget.getWidth() + spacing;
    }

}
