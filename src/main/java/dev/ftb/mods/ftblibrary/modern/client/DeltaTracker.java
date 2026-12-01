package dev.ftb.mods.ftblibrary.modern.client;

import java.lang.reflect.Field;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * The modern {@code DeltaTracker}, reduced to what 1.7.10 has: the render partial tick of the current frame. 1.7.10
 * render events hand it over as a float; {@link #current()} reads it from the game timer.
 */
public final class DeltaTracker {

    private static Field timerField;

    private final float partialTick;

    private DeltaTracker(float partialTick) {
        this.partialTick = partialTick;
    }

    public static DeltaTracker of(float partialTick) {
        return new DeltaTracker(partialTick);
    }

    /** The current frame's partial tick, from {@code Minecraft#timer}. */
    public static DeltaTracker current() {
        try {
            if (timerField == null) {
                timerField = ReflectionHelper.findField(Minecraft.class, "timer", "field_71428_T");
            }
            Timer timer = (Timer) timerField.get(Minecraft.getMinecraft());
            return new DeltaTracker(timer.renderPartialTicks);
        } catch (Exception e) {
            return new DeltaTracker(1F);
        }
    }

    /** {@code runsNormally} is ignored: 1.7.10 has one partial tick (it stops with the game when paused). */
    public float getGameTimeDeltaPartialTick(boolean runsNormally) {
        return partialTick;
    }
}
