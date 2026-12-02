package dev.ftb.mods.ftblibrary.client.gui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.client.icon.IconHelper;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.modern.client.Window;
import dev.ftb.mods.ftblibrary.modern.client.gui.Font;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;
import dev.ftb.mods.ftblibrary.modern.util.Mth;

/**
 * A notification that slides in at the top right for five seconds, as modern toasts do. 1.7.10 has no toast system:
 * the active ones are kept here and drawn by {@link #renderAll} over the HUD and over screens. The frame is 1.7.10's
 * achievement popup background, the same art as the modern advancement toast.
 */
public class SimpleToast {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(
        "textures/gui/achievement/achievement_background.png");
    private static final long DISPLAY_TIME = 5000L;
    private static final long SLIDE_TIME = 600L;
    private static final int WIDTH = 160;
    private static final int HEIGHT = 32;
    private static final int MAX_VISIBLE = 5;
    private static final List<SimpleToast> ACTIVE = new ArrayList<>();

    private boolean hasPlayedSound = false;
    private long shownAt = -1L;

    public static void info(Component title, Component subtitle) {
        add(new SimpleToast() {

            @Override
            public Component getTitle() {
                return title;
            }

            @Override
            public Component getSubtitle() {
                return subtitle;
            }
        });
    }

    public static void error(Component title, Component subtitle) {
        add(new SimpleToast() {

            @Override
            public Component getTitle() {
                return title;
            }

            @Override
            public Component getSubtitle() {
                return subtitle;
            }

            @Override
            public Icon<?> getIcon() {
                return Icons.BARRIER;
            }
        });
    }

    public static void add(SimpleToast toast) {
        synchronized (ACTIVE) {
            ACTIVE.add(toast);
        }
    }

    /** Draws the visible toasts at the top right of the screen; called once per frame. */
    public static void renderAll(GuiGraphics graphics) {
        long now = Minecraft.getSystemTime();
        int screenWidth = Window.get()
            .getGuiScaledWidth();
        synchronized (ACTIVE) {
            int slot = 0;
            for (Iterator<SimpleToast> it = ACTIVE.iterator(); it.hasNext() && slot < MAX_VISIBLE;) {
                SimpleToast toast = it.next();
                if (toast.shownAt < 0L) {
                    toast.shownAt = now;
                }
                long age = now - toast.shownAt;
                if (age >= DISPLAY_TIME + SLIDE_TIME) {
                    it.remove();
                    continue;
                }
                float visible = age < SLIDE_TIME ? age / (float) SLIDE_TIME
                    : age > DISPLAY_TIME ? 1F - (age - DISPLAY_TIME) / (float) SLIDE_TIME : 1F;
                int x = screenWidth - (int) (WIDTH * Mth.clamp(visible, 0F, 1F));
                graphics.pose()
                    .pushMatrix();
                graphics.pose()
                    .translate(x, slot * HEIGHT, 500F);
                toast.render(graphics, Font.get(), age);
                graphics.pose()
                    .popMatrix();
                slot++;
            }
        }
    }

    public void render(GuiGraphics graphics, Font font, long delta) {
        var mc = Minecraft.getMinecraft();

        graphics.blit(BACKGROUND, 0, 0, 96, 202, WIDTH, HEIGHT, 256, 256);

        List<FormattedCharSequence> list = font.split(getSubtitle(), 125);
        var i = isImportant() ? 0x00FF88FF : 0x00FFFF00;

        if (list.size() == 1) {
            graphics.text(font, getTitle(), 30, 7, i | 0xFF000000, true);
            graphics.text(font, list.get(0), 30, 18, -1);
        } else {
            if (delta < 1500L) {
                var k = Mth.floor(Mth.clamp((float) (1500L - delta) / 300F, 0F, 1F) * 255F) << 24 | 67108864;
                graphics.text(font, getTitle(), 30, 11, i | k, true);
            } else {
                var i1 = Mth.floor(Mth.clamp((float) (delta - 1500L) / 300F, 0F, 1F) * 252F) << 24 | 67108864;
                var l = 16 - list.size() * font.lineHeight / 2;

                for (var s : list) {
                    graphics.text(font, s, 30, l, 0x00FFFFFF | i1, true);
                    l += font.lineHeight;
                }
            }
        }

        if (!hasPlayedSound && delta > 0L) {
            hasPlayedSound = true;
            playSound(mc.getSoundHandler());
        }

        IconHelper.renderIcon(getIcon(), graphics, 8, 8, 16, 16);
    }

    public Component getTitle() {
        return Component.literal("<error>");
    }

    public Component getSubtitle() {
        return Component.empty();
    }

    public boolean isImportant() {
        return false;
    }

    public Icon<?> getIcon() {
        return Icons.INFO;
    }

    public void playSound(SoundHandler handler) {}
}
