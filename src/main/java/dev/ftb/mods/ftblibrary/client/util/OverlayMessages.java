package dev.ftb.mods.ftblibrary.client.util;

import net.minecraft.client.Minecraft;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.VanillaComponents;

/** Text above the hotbar (the modern "action bar"), client side. See {@code OverlayMessagePacket}. */
public final class OverlayMessages {

    private OverlayMessages() {}

    public static void show(Component message) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) {
            mc.ingameGUI.func_110326_a(
                VanillaComponents.toVanilla(message)
                    .getFormattedText(),
                false); // setRecordPlaying, without the "now playing" format and rainbow
        }
    }
}
