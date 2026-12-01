package dev.ftb.mods.ftblibrary.modern.util;

import java.util.Random;

import net.minecraft.util.MathHelper;

/** The parts of modern {@code Mth} (MC 26.1) the FTB mods use. */
public final class Mth {

    public static final float PI = (float) Math.PI;
    public static final float HALF_PI = (float) (Math.PI / 2);
    public static final float TWO_PI = (float) (Math.PI * 2);
    public static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
    public static final float RAD_TO_DEG = (float) (180.0 / Math.PI);

    private Mth() {}

    public static float sin(double value) {
        return MathHelper.sin((float) value);
    }

    public static float cos(double value) {
        return MathHelper.cos((float) value);
    }

    public static float sqrt(float value) {
        return (float) Math.sqrt(value);
    }

    public static float atan(double value) {
        return (float) Math.atan(value);
    }

    public static int floor(float value) {
        return MathHelper.floor_float(value);
    }

    public static int floor(double value) {
        return MathHelper.floor_double(value);
    }

    public static long lfloor(double value) {
        return (long) Math.floor(value);
    }

    public static int ceil(float value) {
        return MathHelper.ceiling_float_int(value);
    }

    public static int ceil(double value) {
        return MathHelper.ceiling_double_int(value);
    }

    public static int abs(int value) {
        return Math.abs(value);
    }

    public static float abs(float value) {
        return Math.abs(value);
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    public static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }

    public static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    public static int randomBetweenInclusive(Random random, int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }

    public static float randomBetween(Random random, float min, float max) {
        return random.nextFloat() * (max - min) + min;
    }

    public static int positiveModulo(int value, int mod) {
        return Math.floorMod(value, mod);
    }

    public static double positiveModulo(double value, double mod) {
        return (value % mod + mod) % mod;
    }

    public static float wrapDegrees(float degrees) {
        float f = degrees % 360.0F;
        if (f >= 180.0F) {
            f -= 360.0F;
        }
        if (f < -180.0F) {
            f += 360.0F;
        }
        return f;
    }
}
