package dev.ftb.mods.ftblibrary.modern.client.gui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.FormattedText;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

/**
 * The modern {@code GuiGraphics} (MC 26.1, {@code GuiGraphicsExtractor}) drawn immediately with 1.7.10 GL11 and the
 * {@link Tessellator}: rectangles, gradients, lines, textured quads, text, items, a scissor stack and a 2D pose stack
 * (GL matrix pushes, mirrored here so scissor rectangles follow translations and scales).
 * <p>
 * Colours are ARGB as in modern code. 2D drawing leaves the depth test off; items turn it on for themselves only, so
 * what is drawn after an item covers it (painter's order, as the modern GUI renderer does).
 */
public class GuiGraphics {

    private static final RenderItem ITEM_RENDER = new RenderItem();

    private final Minecraft minecraft;
    private final Pose pose = new Pose();
    private final Deque<int[]> scissorStack = new ArrayDeque<>();
    private Runnable deferredTooltip;

    public GuiGraphics(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public Minecraft minecraft() {
        return minecraft;
    }

    public Pose pose() {
        return pose;
    }

    public int guiWidth() {
        return new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaledWidth();
    }

    public int guiHeight() {
        return new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaledHeight();
    }

    // ---- shapes ---------------------------------------------------------------------------------------------------

    public void fill(int x1, int y1, int x2, int y2, int argb) {
        if (x1 > x2) {
            int t = x1;
            x1 = x2;
            x2 = t;
        }
        if (y1 > y2) {
            int t = y1;
            y1 = y2;
            y2 = t;
        }
        if ((argb >>> 24) == 0 || x1 == x2 || y1 == y2) {
            return;
        }
        beginFlat();
        color(argb);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertex(x1, y2, 0);
        t.addVertex(x2, y2, 0);
        t.addVertex(x2, y1, 0);
        t.addVertex(x1, y1, 0);
        t.draw();
        endFlat();
    }

    /** Vertical gradient from {@code argbTop} to {@code argbBottom}. */
    public void fillGradient(int x1, int y1, int x2, int y2, int argbTop, int argbBottom) {
        beginFlat();
        GL11.glShadeModel(GL11.GL_SMOOTH);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setColorRGBA_I(argbTop & 0xFFFFFF, argbTop >>> 24);
        t.addVertex(x2, y1, 0);
        t.addVertex(x1, y1, 0);
        t.setColorRGBA_I(argbBottom & 0xFFFFFF, argbBottom >>> 24);
        t.addVertex(x1, y2, 0);
        t.addVertex(x2, y2, 0);
        t.draw();
        GL11.glShadeModel(GL11.GL_FLAT);
        endFlat();
    }

    public void horizontalLine(int x1, int x2, int y, int argb) {
        if (x2 < x1) {
            int t = x1;
            x1 = x2;
            x2 = t;
        }
        fill(x1, y, x2 + 1, y + 1, argb);
    }

    public void verticalLine(int x, int y1, int y2, int argb) {
        if (y2 < y1) {
            int t = y1;
            y1 = y2;
            y2 = t;
        }
        fill(x, y1 + 1, x + 1, y2, argb);
    }

    /** Inverts what is under the rectangle (text selection), as vanilla's text field does. */
    public void textHighlight(int x1, int y1, int x2, int y2) {
        GL11.glColor4f(0.0F, 0.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glLogicOp(GL11.GL_OR_REVERSE);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertex(Math.min(x1, x2), Math.max(y1, y2), 0);
        t.addVertex(Math.max(x1, x2), Math.max(y1, y2), 0);
        t.addVertex(Math.max(x1, x2), Math.min(y1, y2), 0);
        t.addVertex(Math.min(x1, x2), Math.min(y1, y2), 0);
        t.draw();
        GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    // ---- textures -------------------------------------------------------------------------------------------------

    /** A quad of {@code texture} with UVs in 0..1, tinted with {@code argb}. */
    public void blit(ResourceLocation texture, float x1, float y1, float x2, float y2, float u0, float u1, float v0,
        float v1, int argb) {
        if ((argb >>> 24) == 0) {
            return;
        }
        minecraft.getTextureManager()
            .bindTexture(texture);
        blitBound(x1, y1, x2, y2, u0, u1, v0, v1, argb);
    }

    /**
     * Same as {@link #blit(ResourceLocation, float, float, float, float, float, float, float, float, int)} with the
     * texture already bound.
     */
    public void blitBound(float x1, float y1, float x2, float y2, float u0, float u1, float v0, float v1, int argb) {
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
        color(argb);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x1, y2, 0, u0, v1);
        t.addVertexWithUV(x2, y2, 0, u1, v1);
        t.addVertexWithUV(x2, y1, 0, u1, v0);
        t.addVertexWithUV(x1, y1, 0, u0, v0);
        t.draw();
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** The modern pixel blit: {@code width x height} pixels at {@code (u, v)} of a {@code texW x texH} texture. */
    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int texW,
        int texH) {
        blit(
            texture,
            x,
            y,
            x + width,
            y + height,
            u / texW,
            (u + width) / texW,
            v / texH,
            (v + height) / texH,
            0xFFFFFFFF);
    }

    /** The texture tiled over the rectangle, each tile {@code tileW x tileH} pixels showing the given UV range. */
    public void blitTiled(ResourceLocation texture, int x1, int y1, int x2, int y2, int tileW, int tileH, float u0,
        float u1, float v0, float v1, int argb) {
        minecraft.getTextureManager()
            .bindTexture(texture);
        for (int ty = y1; ty < y2; ty += tileH) {
            int th = Math.min(tileH, y2 - ty);
            float tv1 = v0 + (v1 - v0) * th / tileH;
            for (int tx = x1; tx < x2; tx += tileW) {
                int tw = Math.min(tileW, x2 - tx);
                float tu1 = u0 + (u1 - u0) * tw / tileW;
                blitBound(tx, ty, tx + tw, ty + th, u0, tu1, v0, tv1, argb);
            }
        }
    }

    // ---- text -----------------------------------------------------------------------------------------------------

    public void text(Font font, String text, int x, int y, int argb, boolean shadow) {
        if (text != null && !text.isEmpty() && (argb >>> 24) != 0) {
            font.draw(text, x, y, argb, shadow);
            resetColor();
        }
    }

    public void text(Font font, String text, int x, int y, int argb) {
        text(font, text, x, y, argb, true);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int argb, boolean shadow) {
        if (text != null && !text.isEmpty() && (argb >>> 24) != 0) {
            font.draw(text, x, y, argb, shadow);
            resetColor();
        }
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int argb) {
        text(font, text, x, y, argb, true);
    }

    public void text(Font font, Component text, int x, int y, int argb, boolean shadow) {
        text(font, text.getVisualOrderText(), x, y, argb, shadow);
    }

    public void text(Font font, Component text, int x, int y, int argb) {
        text(font, text, x, y, argb, true);
    }

    public void centeredText(Font font, Component text, int x, int y, int argb) {
        FormattedCharSequence seq = text.getVisualOrderText();
        text(font, seq, x - font.width(seq) / 2, y, argb, true);
    }

    public void centeredText(Font font, String text, int x, int y, int argb) {
        text(font, text, x - font.width(text) / 2, y, argb, true);
    }

    // ---- items ----------------------------------------------------------------------------------------------------

    public void item(ItemStack stack, int x, int y) {
        if (stack == null || stack.getItem() == null) {
            return;
        }
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ITEM_RENDER.renderItemAndEffectIntoGUI(minecraft.fontRenderer, minecraft.getTextureManager(), stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GL11.glPopAttrib();
        resetColor();
    }

    public void itemDecorations(Font font, ItemStack stack, int x, int y, String countText) {
        if (stack == null || stack.getItem() == null) {
            return;
        }
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        ITEM_RENDER.renderItemOverlayIntoGUI(font.renderer(), minecraft.getTextureManager(), stack, x, y, countText);
        GL11.glPopAttrib();
        resetColor();
    }

    public void itemDecorations(Font font, ItemStack stack, int x, int y) {
        itemDecorations(font, stack, x, y, null);
    }

    // ---- tooltips -------------------------------------------------------------------------------------------------

    public void setTooltipForNextFrame(Font font, List<FormattedCharSequence> lines, int x, int y) {
        if (!lines.isEmpty()) {
            List<FormattedCharSequence> copy = List.copyOf(lines);
            deferredTooltip = () -> renderTooltip(font, copy, x, y);
        }
    }

    public void setTooltipForNextFrame(Font font, Component text, int x, int y) {
        setTooltipForNextFrame(font, List.of(text.getVisualOrderText()), x, y);
    }

    public void setComponentTooltipForNextFrame(Font font, List<? extends FormattedText> lines, int x, int y) {
        List<FormattedCharSequence> seqs = new ArrayList<>(lines.size());
        for (FormattedText line : lines) {
            seqs.add(
                dev.ftb.mods.ftblibrary.modern.locale.Language.getInstance()
                    .getVisualOrder(line));
        }
        setTooltipForNextFrame(font, seqs, x, y);
    }

    /** Draws the tooltip set during this frame, if any; screens call it last. */
    public void renderDeferredElements() {
        if (deferredTooltip != null) {
            Runnable tooltip = deferredTooltip;
            deferredTooltip = null;
            tooltip.run();
        }
    }

    /** Vanilla's tooltip box and placement (GuiScreen#drawHoveringText), with styled lines. */
    public void renderTooltip(Font font, List<FormattedCharSequence> lines, int mouseX, int mouseY) {
        if (lines.isEmpty()) {
            return;
        }
        int width = 0;
        for (FormattedCharSequence line : lines) {
            width = Math.max(width, font.width(line));
        }
        int x = mouseX + 12;
        int y = mouseY - 12;
        int height = 8;
        if (lines.size() > 1) {
            height += 2 + (lines.size() - 1) * 10;
        }
        int screenW = guiWidth();
        int screenH = guiHeight();
        if (x + width > screenW) {
            x -= 28 + width;
        }
        if (y + height + 6 > screenH) {
            y = screenH - height - 6;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 0, 400);
        int bg = 0xF0100010;
        fillGradient(x - 3, y - 4, x + width + 3, y - 3, bg, bg);
        fillGradient(x - 3, y + height + 3, x + width + 3, y + height + 4, bg, bg);
        fillGradient(x - 3, y - 3, x + width + 3, y + height + 3, bg, bg);
        fillGradient(x - 4, y - 3, x - 3, y + height + 3, bg, bg);
        fillGradient(x + width + 3, y - 3, x + width + 4, y + height + 3, bg, bg);
        int border1 = 0x505000FF;
        int border2 = (border1 & 0xFEFEFE) >> 1 | border1 & 0xFF000000;
        fillGradient(x - 3, y - 3 + 1, x - 3 + 1, y + height + 3 - 1, border1, border2);
        fillGradient(x + width + 2, y - 3 + 1, x + width + 3, y + height + 3 - 1, border1, border2);
        fillGradient(x - 3, y - 3, x + width + 3, y - 3 + 1, border1, border1);
        fillGradient(x - 3, y + height + 2, x + width + 3, y + height + 3, border2, border2);
        for (int i = 0; i < lines.size(); i++) {
            text(font, lines.get(i), x, y, 0xFFFFFFFF, true);
            if (i == 0) {
                y += 2;
            }
            y += 10;
        }
        GL11.glPopMatrix();
    }

    // ---- scissor --------------------------------------------------------------------------------------------------

    /** Clips drawing to the rectangle (GUI coordinates, transformed by the pose), intersected with the current one. */
    public void enableScissor(int x1, int y1, int x2, int y2) {
        float[] a = pose.transform(x1, y1);
        float[] b = pose.transform(x2, y2);
        int[] rect = { Math.round(Math.min(a[0], b[0])), Math.round(Math.min(a[1], b[1])),
            Math.round(Math.max(a[0], b[0])), Math.round(Math.max(a[1], b[1])) };
        int[] parent = scissorStack.peek();
        if (parent != null) {
            rect = new int[] { Math.max(rect[0], parent[0]), Math.max(rect[1], parent[1]), Math.min(rect[2], parent[2]),
                Math.min(rect[3], parent[3]) };
        }
        scissorStack.push(rect);
        applyScissor(rect);
    }

    public void disableScissor() {
        scissorStack.pop();
        int[] rect = scissorStack.peek();
        if (rect == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            applyScissor(rect);
        }
    }

    public boolean containsPointInScissor(int x, int y) {
        int[] rect = scissorStack.peek();
        return rect == null || (x >= rect[0] && x < rect[2] && y >= rect[1] && y < rect[3]);
    }

    private void applyScissor(int[] rect) {
        int scale = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaleFactor();
        int w = Math.max(0, rect[2] - rect[0]);
        int h = Math.max(0, rect[3] - rect[1]);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(rect[0] * scale, minecraft.displayHeight - (rect[1] + h) * scale, w * scale, h * scale);
    }

    // ---- GL helpers -----------------------------------------------------------------------------------------------

    private static void beginFlat() {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
    }

    private static void endFlat() {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void color(int argb) {
        GL11.glColor4f(
            ((argb >> 16) & 0xFF) / 255F,
            ((argb >> 8) & 0xFF) / 255F,
            (argb & 0xFF) / 255F,
            (argb >>> 24) / 255F);
    }

    private static void resetColor() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * The modern 2D pose stack ({@code Matrix3x2fStack}) as GL matrix pushes. Translations, scales and rotations go to
     * GL; translations and scales are mirrored to transform scissor rectangles.
     */
    public static final class Pose {

        private final Deque<float[]> stack = new ArrayDeque<>();
        // tx, ty, sx, sy: GUI point = (p * s) + t
        private float[] current = { 0, 0, 1, 1 };

        public Pose pushMatrix() {
            GL11.glPushMatrix();
            stack.push(current.clone());
            return this;
        }

        public Pose popMatrix() {
            GL11.glPopMatrix();
            current = stack.pop();
            return this;
        }

        public Pose translate(float x, float y) {
            GL11.glTranslatef(x, y, 0);
            current[0] += x * current[2];
            current[1] += y * current[3];
            return this;
        }

        /** 1.7.10 needs depth for items and overlays: a z translation goes to GL only. */
        public Pose translate(float x, float y, float z) {
            translate(x, y);
            GL11.glTranslatef(0, 0, z);
            return this;
        }

        public Pose scale(float sx, float sy) {
            GL11.glScalef(sx, sy, 1);
            current[2] *= sx;
            current[3] *= sy;
            return this;
        }

        public Pose scale(float s) {
            return scale(s, s);
        }

        /** Rotation in radians, as modern {@code Matrix3x2f#rotate}. Not mirrored for scissors. */
        public Pose rotate(float radians) {
            GL11.glRotatef((float) Math.toDegrees(radians), 0, 0, 1);
            return this;
        }

        float[] transform(float x, float y) {
            return new float[] { x * current[2] + current[0], y * current[3] + current[1] };
        }
    }
}
