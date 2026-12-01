package dev.ftb.mods.ftblibrary.modern.world.phys;

import dev.ftb.mods.ftblibrary.modern.core.Vec3i;

/** The modern immutable {@code Vec3} (MC 26.1); 1.7.10's {@code net.minecraft.util.Vec3} is pooled and mutable. */
public record Vec3(double x, double y, double z) {

    public static final Vec3 ZERO = new Vec3(0, 0, 0);

    public static Vec3 atCenterOf(Vec3i pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static Vec3 atBottomCenterOf(Vec3i pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    public static Vec3 of(net.minecraft.util.Vec3 vanilla) {
        return new Vec3(vanilla.xCoord, vanilla.yCoord, vanilla.zCoord);
    }

    public Vec3 add(double dx, double dy, double dz) {
        return new Vec3(x + dx, y + dy, z + dz);
    }

    public Vec3 add(Vec3 other) {
        return add(other.x, other.y, other.z);
    }

    public Vec3 subtract(Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    public Vec3 scale(double factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double lengthSqr() {
        return x * x + y * y + z * z;
    }

    public double distanceToSqr(Vec3 other) {
        double dx = other.x - x;
        double dy = other.y - y;
        double dz = other.z - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distanceTo(Vec3 other) {
        return Math.sqrt(distanceToSqr(other));
    }

    public Vec3 normalize() {
        double len = length();
        return len < 1.0E-5 ? ZERO : new Vec3(x / len, y / len, z / len);
    }
}
