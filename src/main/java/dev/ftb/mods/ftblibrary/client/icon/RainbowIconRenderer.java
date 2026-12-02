package dev.ftb.mods.ftblibrary.client.icon;

import net.minecraft.client.Minecraft;

import dev.ftb.mods.ftblibrary.icon.RainbowIcon;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.util.text.RainbowTextColor;

public enum RainbowIconRenderer implements IconRenderer<RainbowIcon> {

    INSTANCE;

    @Override
    public void render(RainbowIcon icon, GuiGraphics graphics, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }

        Integer[] colors = RainbowTextColor.getRainbowColors()
            .get();

        // 1.7.10 has no client tick counter: 20 "ticks" per second of real time.
        int ticks = (int) (Minecraft.getSystemTime() / 50L);
        int color = colors[ticks % colors.length];

        graphics.fill(x, y, x + w, y + h, 0xFF000000 | color);
    }
}
