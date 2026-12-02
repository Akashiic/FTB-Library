package dev.ftb.mods.ftblibrary.client.icon;

import dev.ftb.mods.ftblibrary.icon.BulletIcon;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.MutableColor4I;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;

/** A bevelled square: bright top and left edges, dark bottom and right ones (swapped when inverse). */
public enum BulletIconRenderer implements IconRenderer<BulletIcon> {

    INSTANCE;

    private static final MutableColor4I DEFAULT_COLOR = Color4I.rgb(0xEDEDED)
        .mutable();
    private static final MutableColor4I DEFAULT_BRIGHT_COLOR = Color4I.rgb(0xFFFFFF)
        .mutable();
    private static final MutableColor4I DEFAULT_DARK_COLOR = Color4I.rgb(0xDDDDDD)
        .mutable();

    @Override
    public void render(BulletIcon icon, GuiGraphics graphics, int x, int y, int w, int h) {
        int col, bright, dark;

        if (icon.getColor()
            .isEmpty()) {
            col = DEFAULT_COLOR.rgba();
            bright = DEFAULT_BRIGHT_COLOR.rgba();
            dark = DEFAULT_DARK_COLOR.rgba();
        } else {
            col = icon.getColor()
                .rgba();
            bright = icon.getBrightColor()
                .rgba();
            dark = icon.getDarkColor()
                .rgba();
        }

        boolean inverse = icon.isInverse();
        graphics.fill(x, y + 1, x + 1, y + h - 1, inverse ? dark : bright);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, inverse ? bright : dark);
        graphics.fill(x + 1, y, x + w - 1, y + 1, inverse ? dark : bright);
        graphics.fill(x + 1, y + h - 1, x + w - 1, y + h, inverse ? bright : dark);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, col);
    }
}
