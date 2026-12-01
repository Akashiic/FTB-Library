package dev.ftb.mods.ftblibrary.modern.world.level;

import net.minecraft.world.ChunkCoordIntPair;

import com.mojang.serialization.Codec;

import dev.ftb.mods.ftblibrary.modern.core.BlockPos;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;

/** The modern {@code ChunkPos} (MC 26.1), convertible to 1.7.10's {@link ChunkCoordIntPair}. */
public record ChunkPos(int x, int z) {

    public static final Codec<ChunkPos> CODEC = Codec.INT_STREAM.comapFlatMap(
        stream -> {
            int[] values = stream.toArray();
            return values.length == 2 ? com.mojang.serialization.DataResult.success(new ChunkPos(values[0], values[1]))
                : com.mojang.serialization.DataResult.error(() -> "Expected 2 ints for a ChunkPos");
        },
        pos -> java.util.stream.IntStream.of(pos.x, pos.z));
    public static final StreamCodec<ByteBuf, ChunkPos> STREAM_CODEC = StreamCodec.of(
        (buf, pos) -> buf.writeLong(pos.pack()),
        buf -> unpack(buf.readLong()));
    public static final long INVALID_CHUNK_POS = pack(1875066, 1875066);

    public ChunkPos(BlockPos pos) {
        this(pos.getX() >> 4, pos.getZ() >> 4);
    }

    public static ChunkPos of(ChunkCoordIntPair pair) {
        return new ChunkPos(pair.chunkXPos, pair.chunkZPos);
    }

    public ChunkCoordIntPair toVanilla() {
        return new ChunkCoordIntPair(x, z);
    }

    public static long pack(int x, int z) {
        return x & 0xFFFFFFFFL | (z & 0xFFFFFFFFL) << 32;
    }

    public long pack() {
        return pack(x, z);
    }

    /** The older name of {@link #pack()}. */
    public long toLong() {
        return pack();
    }

    public static ChunkPos unpack(long packed) {
        return new ChunkPos((int) packed, (int) (packed >> 32));
    }

    public static int getX(long packed) {
        return (int) packed;
    }

    public static int getZ(long packed) {
        return (int) (packed >>> 32);
    }

    public static ChunkPos containing(BlockPos pos) {
        return new ChunkPos(pos);
    }

    public int getMinBlockX() {
        return x << 4;
    }

    public int getMinBlockZ() {
        return z << 4;
    }

    public int getMaxBlockX() {
        return (x << 4) + 15;
    }

    public int getMaxBlockZ() {
        return (z << 4) + 15;
    }

    public int getMiddleBlockX() {
        return (x << 4) + 7;
    }

    public int getMiddleBlockZ() {
        return (z << 4) + 7;
    }

    public int getBlockX(int offset) {
        return (x << 4) + offset;
    }

    public int getBlockZ(int offset) {
        return (z << 4) + offset;
    }

    public BlockPos getWorldPosition() {
        return new BlockPos(getMinBlockX(), 0, getMinBlockZ());
    }

    public BlockPos getMiddleBlockPosition(int y) {
        return new BlockPos(getMiddleBlockX(), y, getMiddleBlockZ());
    }

    public int getRegionX() {
        return x >> 5;
    }

    public int getRegionZ() {
        return z >> 5;
    }

    public int getChessboardDistance(ChunkPos other) {
        return Math.max(Math.abs(x - other.x), Math.abs(z - other.z));
    }

    public double distanceSquared(ChunkPos other) {
        double dx = x - other.x;
        double dz = z - other.z;
        return dx * dx + dz * dz;
    }

    @Override
    public String toString() {
        return "[" + x + ", " + z + "]";
    }
}
