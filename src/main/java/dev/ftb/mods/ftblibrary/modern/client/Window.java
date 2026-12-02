package dev.ftb.mods.ftblibrary.modern.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

/** The parts of modern {@code Window} (MC 26.1) the FTB mods use, over 1.7.10's {@link ScaledResolution}. */
public final class Window {

    private static final Window INSTANCE = new Window();

    private Window() {}

    public static Window get() {
        return INSTANCE;
    }

    private static ScaledResolution scaled() {
        Minecraft mc = Minecraft.getMinecraft();
        return new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
    }

    public int getGuiScaledWidth() {
        return scaled().getScaledWidth();
    }

    public int getGuiScaledHeight() {
        return scaled().getScaledHeight();
    }

    public int getGuiScale() {
        return scaled().getScaleFactor();
    }

    public int getScreenWidth() {
        return Minecraft.getMinecraft().displayWidth;
    }

    public int getScreenHeight() {
        return Minecraft.getMinecraft().displayHeight;
    }

    public int getWidth() {
        return getScreenWidth();
    }

    public int getHeight() {
        return getScreenHeight();
    }
}
