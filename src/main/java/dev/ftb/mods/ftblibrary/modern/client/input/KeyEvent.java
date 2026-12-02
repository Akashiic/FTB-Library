package dev.ftb.mods.ftblibrary.modern.client.input;

import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;

/**
 * The modern {@code KeyEvent} (MC 26.1) with LWJGL 2 key codes and GLFW-style modifier bits, built from 1.7.10's
 * keyboard event state ({@link #current()}).
 */
public record KeyEvent(int key, int scancode, int modifiers) {

    public static final int MOD_SHIFT = 0x1;
    public static final int MOD_CONTROL = 0x2;
    public static final int MOD_ALT = 0x4;
    public static final int MOD_SUPER = 0x8;
    public static final int MOD_CAPS_LOCK = 0x10;
    public static final int MOD_NUM_LOCK = 0x20;

    /** The modifier keys held now. */
    public static int currentModifiers() {
        int m = 0;
        if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
            m |= MOD_SHIFT;
        }
        if (GuiScreen.isCtrlKeyDown()) {
            m |= MOD_CONTROL;
        }
        if (Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU)) {
            m |= MOD_ALT;
        }
        if (Keyboard.isKeyDown(Keyboard.KEY_LMETA) || Keyboard.isKeyDown(Keyboard.KEY_RMETA)) {
            m |= MOD_SUPER;
        }
        return m;
    }

    public static KeyEvent current() {
        return new KeyEvent(Keyboard.getEventKey(), Keyboard.getEventKey(), currentModifiers());
    }

    public boolean hasShiftDown() {
        return (modifiers & MOD_SHIFT) != 0;
    }

    /** Control, or Command on macOS, as 1.7.10's {@link GuiScreen#isCtrlKeyDown()}. */
    public boolean hasControlDown() {
        return (modifiers & MOD_CONTROL) != 0;
    }

    public boolean hasAltDown() {
        return (modifiers & MOD_ALT) != 0;
    }

    public boolean isEscape() {
        return key == Keyboard.KEY_ESCAPE;
    }

    public boolean isConfirmation() {
        return key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER || key == Keyboard.KEY_SPACE;
    }

    private boolean ctrlOnly(int k) {
        return key == k && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public boolean isSelectAll() {
        return ctrlOnly(Keyboard.KEY_A);
    }

    public boolean isCopy() {
        return ctrlOnly(Keyboard.KEY_C);
    }

    public boolean isPaste() {
        return ctrlOnly(Keyboard.KEY_V);
    }

    public boolean isCut() {
        return ctrlOnly(Keyboard.KEY_X);
    }

    public boolean isLeft() {
        return key == Keyboard.KEY_LEFT;
    }

    public boolean isRight() {
        return key == Keyboard.KEY_RIGHT;
    }

    public boolean isUp() {
        return key == Keyboard.KEY_UP;
    }

    public boolean isDown() {
        return key == Keyboard.KEY_DOWN;
    }
}
