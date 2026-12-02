package dev.ftb.mods.ftblibrary.icon;

import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.client.icon.IconRenderer;
import dev.ftb.mods.ftblibrary.client.icon.TextureAtlasSpriteIconRenderer;

public class TextureAtlasSpriteIcon extends Icon<TextureAtlasSpriteIcon> {

    private final ResourceLocation spriteId;
    private final Color4I color;

    public TextureAtlasSpriteIcon(ResourceLocation spriteId) {
        this(spriteId, Color4I.WHITE);
    }

    public TextureAtlasSpriteIcon(ResourceLocation spriteId, Color4I color) {
        this.spriteId = spriteId;
        this.color = color;
    }

    /** Modern sprite id, e.g. {@code minecraft:block/stone}; resolved against the 1.7.10 atlases when drawn. */
    public ResourceLocation getSpriteId() {
        return spriteId;
    }

    public Color4I getColor() {
        return color;
    }

    @Override
    public TextureAtlasSpriteIcon copy() {
        return new TextureAtlasSpriteIcon(spriteId);
    }

    @Override
    public TextureAtlasSpriteIcon withColor(Color4I color) {
        return new TextureAtlasSpriteIcon(spriteId, color);
    }

    @Override
    public TextureAtlasSpriteIcon withTint(Color4I c) {
        return withColor(color.withTint(c));
    }

    @Override
    public IconRenderer<TextureAtlasSpriteIcon> getRenderer() {
        return TextureAtlasSpriteIconRenderer.INSTANCE;
    }
}
