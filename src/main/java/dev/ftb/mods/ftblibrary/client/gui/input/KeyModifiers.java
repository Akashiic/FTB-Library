package dev.ftb.mods.ftblibrary.client.gui.input;

import dev.ftb.mods.ftblibrary.modern.client.input.KeyEvent;


public class KeyModifiers {
    public static final KeyModifiers NONE = new KeyModifiers(0);

    public final int modifiers;

    public KeyModifiers(int m) {
        modifiers = m;
    }

    public boolean shift() {
        return (modifiers & KeyEvent.MOD_SHIFT) != 0;
    }

    public boolean control() {
        return (modifiers & KeyEvent.MOD_CONTROL) != 0;
    }

    public boolean alt() {
        return (modifiers & KeyEvent.MOD_ALT) != 0;
    }

    public boolean start() {
        return (modifiers & KeyEvent.MOD_SUPER) != 0;
    }

    public boolean numLock() {
        return (modifiers & KeyEvent.MOD_NUM_LOCK) != 0;
    }

    public boolean capsLock() {
        return (modifiers & KeyEvent.MOD_CAPS_LOCK) != 0;
    }

    public boolean onlyControl() {
        return control() && !shift() && !alt();
    }
}
