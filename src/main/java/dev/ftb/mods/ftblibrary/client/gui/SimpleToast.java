package dev.ftb.mods.ftblibrary.client.gui;

import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.client.icon.IconHelper;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import net.minecraft.client.Minecraft;
import dev.ftb.mods.ftblibrary.modern.client.gui.Font;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.sounds.SoundManager;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import net.minecraft.util.ResourceLocation;
import dev.ftb.mods.ftblibrary.modern.util.Mth;

public class SimpleToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = Identifiers.parse("toast/advancement");
    private boolean hasPlayedSound = false;
    private Visibility visibility = Visibility.SHOW;

    public static void info(Component title, Component subtitle) {
        Minecraft.getMinecraft().getToastManager().addToast(
                new SimpleToast() {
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
        Minecraft.getMinecraft().getToastManager().addToast(
                new SimpleToast() {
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

    @Override
    public Visibility getWantedVisibility() {
        return visibility;
    }

    @Override
    public void update(ToastManager toastManager, long delta) {
        visibility = delta >= 5000L * toastManager.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }

    @Override
    public void extractRenderState(GuiGraphics graphics, Font font, long delta) {
        var mc = Minecraft.getMinecraft();

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_SPRITE, 0, 0, 160, 32);

        var list = mc.fontRenderer.split(getSubtitle(), 125);
        var i = isImportant() ? 0x00FF88FF : 0x00FFFF00;

        if (list.size() == 1) {
            graphics.text(mc.fontRenderer, getTitle(), 30, 7, i | 0xFF000000, true);
            graphics.text(mc.fontRenderer, list.getFirst(), 30, 18, -1);
        } else {
            if (delta < 1500L) {
                var k = Mth.floor(Mth.clamp((float) (1500L - delta) / 300F, 0F, 1F) * 255F) << 24 | 67108864;
                graphics.text(mc.fontRenderer, getTitle(), 30, 11, i | k, true);
            } else {
                var i1 = Mth.floor(Mth.clamp((float) (delta - 1500L) / 300F, 0F, 1F) * 252F) << 24 | 67108864;
                var l = 16 - list.size() * mc.fontRenderer.lineHeight / 2;

                for (var s : list) {
                    graphics.text(mc.fontRenderer, s, 30, l, 0x00FFFFFF | i1, true);
                    l += mc.fontRenderer.lineHeight;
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

    public void playSound(SoundManager handler) {
    }
}
