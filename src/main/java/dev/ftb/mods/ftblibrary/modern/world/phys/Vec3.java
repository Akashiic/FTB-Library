package dev.ftb.mods.ftblibrary.modern.world.phys;

import net.minecraft.entity.Entity;

import dev.ftb.mods.ftblibrary.modern.core.Vec3i;
import dev.ftb.mods.ftblibrary.modern.util.Mth;

/**
 * The modern immutable {@code Vec3} (MC 26.1); 1.7.10's {@code net.minecraft.util.Vec3} is pooled and mutable. Like
 * the modern class, the coordinates are public fields and accessor methods both.
 */
public final class Vec3 {

    public static final Vec3 ZERO = new Vec3(0, 0, 0);

    public final double x;
    public final double y;
    public final double z;

    public Vec3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double z() {
        return z;
    }

    public static Vec3 atCenterOf(Vec3i pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static Vec3 atBottomCenterOf(Vec3i pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    public static Vec3 of(net.minecraft.util.Vec3 vanilla) {
        return new Vec3(vanilla.xCoord, vanilla.yCoord, vanilla.zCoord);
    }

    /** Modern {@code entity.position()}: the entity's feet. */
    public static Vec3 position(Entity entity) {
        return new Vec3(entity.posX, entity.boundingBox.minY, entity.posZ);
    }

    /**
     * Modern {@code entity.getPosition(partialTick)}: the feet, interpolated between the last tick and this one (client
     * players carry their eye offset in {@code yOffset}).
     */
    public static Vec3 position(Entity entity, float partialTick) {
        return new Vec3(
            Mth.lerp(partialTick, entity.prevPosX, entity.posX),
            Mth.lerp(partialTick, entity.prevPosY, entity.posY) - entity.yOffset,
            Mth.lerp(partialTick, entity.prevPosZ, entity.posZ));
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

    public Vec3 subtract(double dx, double dy, double dz) {
        return new Vec3(x - dx, y - dy, z - dz);
    }

    public Vec3 scale(double factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    public Vec3 multiply(double fx, double fy, double fz) {
        return new Vec3(x * fx, y * fy, z * fz);
    }

    /** Modern {@code Vec3#lerp}: the point at {@code delta} of the way from this to {@code other}. */
    public Vec3 lerp(Vec3 other, double delta) {
        return new Vec3(Mth.lerp(delta, x, other.x), Mth.lerp(delta, y, other.y), Mth.lerp(delta, z, other.z));
    }

    public double dot(Vec3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double lengthSqr() {
        return x * x + y * y + z * z;
    }

    public double horizontalDistanceSqr() {
        return x * x + z * z;
    }

    public double distanceToSqr(Vec3 other) {
        double dx = other.x - x;
        double dy = other.y - y;
        double dz = other.z - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distanceToSqr(double ox, double oy, double oz) {
        double dx = ox - x;
        double dy = oy - y;
        double dz = oz - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distanceTo(Vec3 other) {
        return Math.sqrt(distanceToSqr(other));
    }

    public Vec3 normalize() {
        double len = length();
        return len < 1.0E-5 ? ZERO : new Vec3(x / len, y / len, z / len);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Vec3 v && Double.compare(v.x, x) == 0
            && Double.compare(v.y, y) == 0
            && Double.compare(v.z, z) == 0;
    }

    @Override
    public int hashCode() {
        long h = Double.doubleToLongBits(x);
        h = 31 * h + Double.doubleToLongBits(y);
        h = 31 * h + Double.doubleToLongBits(z);
        return (int) (h ^ (h >>> 32));
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}
