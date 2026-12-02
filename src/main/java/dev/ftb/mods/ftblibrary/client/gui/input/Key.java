package dev.ftb.mods.ftblibrary.client.gui.input;

import net.minecraft.client.Minecraft;

import org.lwjgl.input.Keyboard;

import dev.ftb.mods.ftblibrary.modern.client.KeyMapping;
import dev.ftb.mods.ftblibrary.modern.client.input.KeyEvent;

/** A key press in a GUI; key codes are LWJGL 2 codes ({@code Keyboard.KEY_*}). */
public record Key(KeyEvent event) {

    public boolean is(int k) {
        return event.key() == k;
    }

    /** The 1.7.10 key binding code of this key. */
    public int getInputMapping() {
        return event.key();
    }

    public boolean esc() {
        return event.isEscape();
    }

    public boolean escOrInventory() {
        return esc() || event.key() == Minecraft.getMinecraft().gameSettings.keyBindInventory.getKeyCode();
    }

    public boolean enter() {
        return is(Keyboard.KEY_RETURN) || is(Keyboard.KEY_NUMPADENTER);
    }

    public boolean backspace() {
        return is(Keyboard.KEY_BACK);
    }

    public boolean cut() {
        return event.isCut();
    }

    public boolean paste() {
        return event.isPaste();
    }

    public boolean copy() {
        return event.isCopy();
    }

    public boolean selectAll() {
        return event.isSelectAll();
    }

    public boolean deselectAll() {
        return is(Keyboard.KEY_D) && event.hasControlDown() && !event.hasShiftDown() && !event.hasAltDown();
    }

    public KeyModifiers modifiers() {
        return new KeyModifiers(event.modifiers());
    }

    public boolean matches(KeyMapping keyMapping) {
        return keyMapping.matches(event.key());
    }

    public boolean matches(net.minecraft.client.settings.KeyBinding keyBinding) {
        return keyBinding.getKeyCode() == event.key();
    }
}
