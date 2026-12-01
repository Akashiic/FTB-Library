package dev.ftb.mods.ftblibrary.client.gui.widget;

import java.util.Optional;

import dev.ftb.mods.ftblibrary.client.gui.WidgetType;
import dev.ftb.mods.ftblibrary.client.gui.theme.Theme;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.math.Bits;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.Style;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;
import dev.ftb.mods.ftblibrary.modern.util.Mth;
import dev.ftb.mods.ftblibrary.util.TooltipList;

public class TextField extends Widget {

    public int textFlags = 0;
    public int minWidth = 0;
    public int maxWidth = 5000;
    public int textSpacing = 10;
    public float scale = 1.0F;
    public Color4I textColor = Icon.empty();
    public boolean trim = false;
    private FormattedCharSequence[] formattedText = new FormattedCharSequence[0];
    private Component rawText = Component.empty();
    private boolean tooltip = false;

    public TextField(Panel panel) {
        super(panel);
    }

    public TextField addFlags(int flags) {
        textFlags |= flags;
        return this;
    }

    public TextField setMinWidth(int width) {
        minWidth = width;
        return this;
    }

    public TextField setMaxWidth(int width) {
        maxWidth = width;
        return this;
    }

    public TextField setColor(Color4I color) {
        textColor = color;
        return this;
    }

    public TextField setScale(float s) {
        scale = s;
        return this;
    }

    public TextField setSpacing(int s) {
        textSpacing = s;
        return this;
    }

    public TextField setTrim() {
        trim = true;
        return this;
    }

    public TextField showTooltipForLongText() {
        tooltip = true;
        return this;
    }

    public TextField setText(Component txt) {
        var theme = getGui().getTheme();

        rawText = txt;
        formattedText = theme.getFont()
            .split(
                Component.literal("")
                    .append(txt),
                maxWidth)
            .toArray(new FormattedCharSequence[0]);

        return resize(theme);
    }

    public TextField setText(String txt) {
        return setText(Component.literal(txt));
    }

    public TextField reflow() {
        var theme = getGui().getTheme();

        formattedText = theme.getFont()
            .split(rawText, (int) (maxWidth / scale))
            .toArray(new FormattedCharSequence[0]);

        return resize(theme);
    }

    public TextField resize(Theme theme) {
        setWidth(0);

        for (var s : getDisplayedText()) {
            setWidth(Math.max(width, (int) ((float) theme.getStringWidth(s) * scale)));
        }

        setWidth(Mth.clamp(width, minWidth, maxWidth));
        setHeight(
            (int) ((float) (Math.max(1, formattedText.length) * textSpacing - (textSpacing - theme.getFontHeight() + 1))
                * scale));
        return this;
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        if (tooltip && formattedText.length > 1) {
            list.add(rawText);
        }
    }

    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {}

    private FormattedCharSequence[] getDisplayedText() {
        return trim && formattedText.length > 0 ? new FormattedCharSequence[] { formattedText[0] } : formattedText;
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        drawBackground(graphics, theme, x, y, w, h);

        if (formattedText.length != 0) {
            var centered = Bits.getFlag(textFlags, Theme.CENTERED);
            var centeredV = Bits.getFlag(textFlags, Theme.CENTERED_V);
            var col = textColor;
            if (col.isEmpty()) {
                col = theme.getContentColor(WidgetType.mouseOver(Bits.getFlag(textFlags, Theme.MOUSE_OVER)));
            }

            var tx = x + (centered ? w / 2 : 0);
            var ty = y + (centeredV ? (h - theme.getFontHeight()) / 2 : 0);
            int i;
            if (scale == 1.0F) {
                for (i = 0; i < getDisplayedText().length; ++i) {
                    theme.drawString(graphics, formattedText[i], tx, ty + i * textSpacing, col, textFlags);
                }
            } else {
                graphics.pose()
                    .pushMatrix();
                graphics.pose()
                    .translate(tx, ty);
                graphics.pose()
                    .scale(scale, scale);

                for (i = 0; i < getDisplayedText().length; ++i) {
                    theme.drawString(graphics, formattedText[i], 0, i * textSpacing, col, textFlags);
                }

                graphics.pose()
                    .popMatrix();
            }
        }
    }

    public Optional<Style> getClickableStyleAt(Theme theme, int mouseX, int mouseY) {
        int line = (mouseY - getY()) / textSpacing;

        if (line >= 0 && line < getDisplayedText().length) {
            boolean centered = Bits.getFlag(textFlags, Theme.CENTERED);
            int textWidth = theme.getFont()
                .width(formattedText[line]);
            int xStart = centered ? getX() + (width - textWidth) / 2 : getX();

            if (mouseX >= xStart && mouseX <= xStart + textWidth) {
                // The piece under the mouse, if it has a click or hover event (upstream's style finder).
                int pieceX = xStart;
                for (var segment : formattedText[line].segments()) {
                    int pieceW = theme.getFont()
                        .width(FormattedCharSequence.forward(segment.text(), segment.style()));
                    if (mouseX >= pieceX && mouseX < pieceX + pieceW) {
                        Style style = segment.style();
                        return style.getHoverEvent() != null || style.getClickEvent() != null ? Optional.of(style)
                            : Optional.empty();
                    }
                    pieceX += pieceW;
                }
            }
        }
        return Optional.empty();
    }
}
