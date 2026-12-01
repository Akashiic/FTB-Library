package dev.ftb.mods.ftblibrary.client.icon;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;

import dev.ftb.mods.ftblibrary.icon.FaceIcon;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ImageIcon;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;

/**
 * EntityPlayer heads from skins. 1.7.10's skin manager only finds textures in profile properties, which a bare profile
 * (a
 * team member who is offline, say) lacks: those are filled from the session server first, off the game thread.
 */
public enum FaceIconRenderer implements IconRenderer<FaceIcon> {

    INSTANCE;

    private static final ExecutorService PROFILE_FILLER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FTB Library face loader");
        t.setDaemon(true);
        return t;
    });

    public static void requestFaceFromSkinManager(FaceIcon faceIcon) {
        PROFILE_FILLER.submit(() -> {
            Minecraft mc = Minecraft.getMinecraft();
            GameProfile profile = faceIcon.profile;
            try {
                if (!profile.getProperties()
                    .containsKey("textures") && profile.getId() != null) {
                    profile = mc.func_152347_ac()
                        .fillProfileProperties(profile, false);
                }
            } catch (Exception e) {
                FaceIcon.LOGGER.warn("Failed to fetch the profile of {}: {}", faceIcon.profile.getName(), e.toString());
            }
            GameProfile filled = profile;
            mc.func_152344_a(
                () -> mc.func_152342_ad()
                    .func_152790_a(filled, (type, location) -> {
                        if (type == MinecraftProfileTexture.Type.SKIN) {
                            faceIcon.setSkin(new ImageIcon(location));
                        }
                    }, false));
        });
    }

    public static FaceIcon.FaceData getDefaultFaceData(FaceIcon faceIcon) {
        Icon<?> defaultFace = new ImageIcon(AbstractClientPlayer.locationStevePng);
        return new FaceIcon.FaceData(defaultFace, defaultFace.withUV(8F, 8F, 8F, 8F, 64F, 32F), Icon.empty());
    }

    @Override
    public void render(FaceIcon icon, GuiGraphics graphics, int x, int y, int w, int h) {
        IconHelper.renderIcon(icon.getHead(), graphics, x, y, w, h);
        IconHelper.renderIcon(icon.getHat(), graphics, x, y, w, h);
    }
}
