package dev.ftb.mods.ftblibrary.client.icon;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import org.jspecify.annotations.Nullable;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.icon.ImageIcon;
import dev.ftb.mods.ftblibrary.math.PixelBuffer;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;

/**
 * Draws a texture (or a part of it, tinted, optionally tiled). Images from {@code file://} URIs are read once into a
 * {@link DynamicTexture} registered under the icon's {@code remote_image:} id; a file that cannot be read draws
 * {@link ImageIcon#MISSING_IMAGE}.
 */
public enum ImageIconRenderer implements IconRenderer<ImageIcon> {

    INSTANCE;

    private static final Map<ResourceLocation, Boolean> LOADED_FILES = new ConcurrentHashMap<>();

    private static ResourceLocation textureFor(ImageIcon icon) {
        if (icon.uri == null) {
            return icon.texture;
        }
        boolean ok = LOADED_FILES.computeIfAbsent(icon.texture, location -> {
            try (InputStream in = icon.uri.toURL()
                .openStream()) {
                BufferedImage image = ImageIO.read(in);
                if (image == null) {
                    return false;
                }
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .loadTexture(location, new DynamicTexture(image));
                return true;
            } catch (Exception e) {
                FTBLibrary.LOGGER.warn("Can't load image {}: {}", icon.uri, e.toString());
                return false;
            }
        });
        return ok ? icon.texture : ImageIcon.MISSING_IMAGE;
    }

    @Override
    public void render(ImageIcon icon, GuiGraphics graphics, int x, int y, int w, int h) {
        ResourceLocation texture = textureFor(icon);
        int color = icon.color.rgba();
        if (icon.tileSize <= 0D) {
            graphics.blit(texture, x, y, x + w, y + h, icon.minU, icon.maxU, icon.minV, icon.maxV, color);
        } else {
            int tile = (int) icon.tileSize;
            graphics
                .blitTiled(texture, x, y, x + w, y + h, tile, tile, icon.minU, icon.maxU, icon.minV, icon.maxV, color);
        }
    }

    @Override
    public boolean hasPixelBuffer(ImageIcon icon) {
        return true;
    }

    @Override
    public @Nullable PixelBuffer createPixelBuffer(ImageIcon icon) {
        try {
            if (icon.uri == null) {
                try (InputStream in = Minecraft.getMinecraft()
                    .getResourceManager()
                    .getResource(icon.texture)
                    .getInputStream()) {
                    return PixelBuffer.from(in);
                }
            }
            try (InputStream in = icon.uri.toURL()
                .openStream()) {
                return PixelBuffer.from(ImageIO.read(in));
            }
        } catch (Exception ex) {
            return null;
        }
    }

    @Override
    public double aspectRatio(ImageIcon icon) {
        if (icon.maxV == icon.minV) {
            return 1.0;
        }
        return (icon.maxU - icon.minU) / (icon.maxV - icon.minV);
    }

    @Override
    public boolean isAspectRatioKnown() {
        return true;
    }
}
