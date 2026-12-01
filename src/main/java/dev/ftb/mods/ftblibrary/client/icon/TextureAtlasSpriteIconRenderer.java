package dev.ftb.mods.ftblibrary.client.icon;

import dev.ftb.mods.ftblibrary.icon.TextureAtlasSpriteIcon;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;

public enum TextureAtlasSpriteIconRenderer implements IconRenderer<TextureAtlasSpriteIcon> {
    INSTANCE;

    @Override
    public void render(TextureAtlasSpriteIcon icon, GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon.getSpriteRef().sprite(), x, y, w, h, icon.getColor().rgba());
    }
}
