package dev.ftb.mods.ftblibrary.modern.core;

import java.util.stream.IntStream;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;

/**
 * The modern {@code BlockPos} (MC 26.1); 1.7.10 passes block coordinates as three ints. {@link #asLong()} uses the
 * modern packing (26 bits x, 26 bits z, 12 bits y), which fits 1.7.10's 0..255 height.
 */
public class BlockPos extends Vec3i {

    public static final BlockPos ZERO = new BlockPos(0, 0, 0);
    public static final Codec<BlockPos> CODEC = Codec.INT_STREAM.comapFlatMap(stream -> {
        int[] v = stream.toArray();
        return v.length == 3 ? DataResult.success(new BlockPos(v[0], v[1], v[2]))
            : DataResult.error(() -> "Expected 3 ints for a BlockPos");
    }, pos -> IntStream.of(pos.getX(), pos.getY(), pos.getZ()));
    public static final StreamCodec<ByteBuf, BlockPos> STREAM_CODEC = StreamCodec.of(
        (buf, pos) -> buf.writeLong(pos.asLong()),
        buf -> of(buf.readLong()));

    private static final int PACKED_HORIZONTAL_LENGTH = 26;
    private static final int PACKED_Y_LENGTH = 12;
    private static final long PACKED_X_MASK = (1L << PACKED_HORIZONTAL_LENGTH) - 1L;
    private static final long PACKED_Y_MASK = (1L << PACKED_Y_LENGTH) - 1L;
    private static final long PACKED_Z_MASK = (1L << PACKED_HORIZONTAL_LENGTH) - 1L;
    private static final int Z_OFFSET = PACKED_Y_LENGTH;
    private static final int X_OFFSET = PACKED_Y_LENGTH + PACKED_HORIZONTAL_LENGTH;

    public BlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public static BlockPos containing(double x, double y, double z) {
        return new BlockPos(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
    }

    /** The block an entity stands in, as modern {@code Entity#blockPosition()}. */
    public static BlockPos of(Entity entity) {
        return containing(entity.posX, entity.posY, entity.posZ);
    }

    public static long asLong(int x, int y, int z) {
        long l = 0L;
        l |= (x & PACKED_X_MASK) << X_OFFSET;
        l |= (y & PACKED_Y_MASK);
        return l | (z & PACKED_Z_MASK) << Z_OFFSET;
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    public static int getX(long packed) {
        return (int) (packed << 64 - X_OFFSET - PACKED_HORIZONTAL_LENGTH >> 64 - PACKED_HORIZONTAL_LENGTH);
    }

    public static int getY(long packed) {
        return (int) (packed << 64 - PACKED_Y_LENGTH >> 64 - PACKED_Y_LENGTH);
    }

    public static int getZ(long packed) {
        return (int) (packed << 64 - Z_OFFSET - PACKED_HORIZONTAL_LENGTH >> 64 - PACKED_HORIZONTAL_LENGTH);
    }

    public static BlockPos of(long packed) {
        return new BlockPos(getX(packed), getY(packed), getZ(packed));
    }

    public BlockPos offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : new BlockPos(getX() + dx, getY() + dy, getZ() + dz);
    }

    public BlockPos above() {
        return offset(0, 1, 0);
    }

    public BlockPos above(int n) {
        return offset(0, n, 0);
    }

    public BlockPos below() {
        return offset(0, -1, 0);
    }

    public BlockPos below(int n) {
        return offset(0, -n, 0);
    }

    public BlockPos atY(int y) {
        return new BlockPos(getX(), y, getZ());
    }

    public String toShortString() {
        return getX() + ", " + getY() + ", " + getZ();
    }
}
