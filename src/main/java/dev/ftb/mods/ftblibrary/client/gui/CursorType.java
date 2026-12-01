package dev.ftb.mods.ftblibrary.client.gui;

/**
 * Mouse cursor shapes. LWJGL 2 (1.7.10) has no standard system cursors, only custom images, so {@link #set} does
 * nothing in this port: the cursor stays the arrow. To be checked whether drawn cursors are worth adding.
 */
public enum CursorType {

    ARROW,
    IBEAM,
    CROSSHAIR,
    HAND,
    HRESIZE,
    VRESIZE,
    MOVE;

    public static void set(CursorType type) {}
}
