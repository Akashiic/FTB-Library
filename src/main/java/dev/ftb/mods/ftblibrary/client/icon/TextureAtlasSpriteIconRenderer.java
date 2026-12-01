package dev.ftb.mods.ftblibrary.client.icon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.icon.TextureAtlasSpriteIcon;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;

/**
 * A sprite of the block or item atlas. Modern sprite ids ({@code minecraft:block/stone}, {@code minecraft:item/apple})
 * are looked up as 1.7.10 icon names in the matching atlas: {@code block/} and {@code item/} are dropped, and the
 * {@code minecraft:} namespace too, as 1.7.10 registers vanilla icons without it.
 * <p>
 * Other sprite ids ({@code ftblibrary:icons/accept}) are modern GUI atlas sprites, which 1.7.10 has no atlas for: they
 * are drawn from their texture file, {@code <namespace>:textures/<path>.png}, as modern atlases find them.
 */
public enum TextureAtlasSpriteIconRenderer implements IconRenderer<TextureAtlasSpriteIcon> {

    INSTANCE;

    @Override
    public void render(TextureAtlasSpriteIcon icon, GuiGraphics graphics, int x, int y, int w, int h) {
        ResourceLocation id = icon.getSpriteId();
        String path = id.getResourcePath();
        boolean item = path.startsWith("item/") || path.startsWith("items/");
        boolean block = path.startsWith("block/") || path.startsWith("blocks/");
        if (!item && !block) {
            graphics.blit(
                new ResourceLocation(id.getResourceDomain(), "textures/" + path + ".png"),
                x,
                y,
                x + w,
                y + h,
                0F,
                1F,
                0F,
                1F,
                icon.getColor()
                    .rgba());
            return;
        }
        ResourceLocation atlasLocation = item ? TextureMap.locationItemsTexture : TextureMap.locationBlocksTexture;
        Minecraft mc = Minecraft.getMinecraft();
        if (!(mc.getTextureManager()
            .getTexture(atlasLocation) instanceof TextureMap atlas)) {
            return;
        }
        String name = path.contains("/") ? path.substring(path.indexOf('/') + 1) : path;
        String spriteName = "minecraft".equals(id.getResourceDomain()) ? name : id.getResourceDomain() + ":" + name;
        IIcon sprite = atlas.getAtlasSprite(spriteName);
        graphics.blit(
            atlasLocation,
            x,
            y,
            x + w,
            y + h,
            sprite.getMinU(),
            sprite.getMaxU(),
            sprite.getMinV(),
            sprite.getMaxV(),
            icon.getColor()
                .rgba());
    }
}
