package dev.ftb.mods.ftblibrary.modern.core;

import java.util.Objects;

/** The modern {@code Vec3i} (MC 26.1): an immutable integer vector. */
public class Vec3i implements Comparable<Vec3i> {

    public static final Vec3i ZERO = new Vec3i(0, 0, 0);

    private final int x;
    private final int y;
    private final int z;

    public Vec3i(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public double distSqr(Vec3i other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public int distManhattan(Vec3i other) {
        return Math.abs(other.x - x) + Math.abs(other.y - y) + Math.abs(other.z - z);
    }

    @Override
    public int compareTo(Vec3i o) {
        if (y != o.y) {
            return Integer.compare(y, o.y);
        }
        return z != o.z ? Integer.compare(z, o.z) : Integer.compare(x, o.x);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Vec3i v && x == v.x && y == v.y && z == v.z);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{x=" + x + ", y=" + y + ", z=" + z + "}";
    }
}
