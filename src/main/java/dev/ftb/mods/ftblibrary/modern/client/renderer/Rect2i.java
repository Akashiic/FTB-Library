package dev.ftb.mods.ftblibrary.modern.client.renderer;

/** The modern {@code Rect2i} (MC 26.1): an integer rectangle. */
public record Rect2i(int x, int y, int width, int height) {

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean contains(int px, int py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
}
