package dev.ftb.mods.ftblibrary.modern.core;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import io.netty.buffer.ByteBuf;

/** The modern {@code UUIDUtil} (MC 26.1) codecs: four ints in data, two longs on the network. */
public final class UUIDUtil {

    public static final Codec<UUID> CODEC = Codec.INT_STREAM.comapFlatMap(
        stream -> {
            int[] ints = stream.toArray();
            return ints.length == 4 ? DataResult.success(uuidFromIntArray(ints))
                : DataResult.error(() -> "Expected 4 ints for a UUID, got " + Arrays.toString(ints));
        },
        uuid -> IntStream.of(uuidToIntArray(uuid)));
    public static final Codec<UUID> STRING_CODEC = Codec.STRING.comapFlatMap(s -> {
        try {
            return DataResult.success(UUID.fromString(s));
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> "Invalid UUID " + s + ": " + e.getMessage());
        }
    }, UUID::toString);
    /** Either form when reading, the int array when writing (modern {@code AUTHLIB_CODEC} reads both too). */
    public static final Codec<UUID> LENIENT_CODEC = Codec.withAlternative(CODEC, STRING_CODEC);
    public static final StreamCodec<ByteBuf, UUID> STREAM_CODEC = StreamCodec.of(
        (buf, uuid) -> FriendlyByteBuf.wrap(buf)
            .writeUUID(uuid),
        buf -> FriendlyByteBuf.wrap(buf)
            .readUUID());

    private UUIDUtil() {}

    public static UUID uuidFromIntArray(int[] ints) {
        return new UUID((long) ints[0] << 32 | ints[1] & 0xFFFFFFFFL, (long) ints[2] << 32 | ints[3] & 0xFFFFFFFFL);
    }

    public static int[] uuidToIntArray(UUID uuid) {
        long most = uuid.getMostSignificantBits();
        long least = uuid.getLeastSignificantBits();
        return new int[] { (int) (most >> 32), (int) most, (int) (least >> 32), (int) least };
    }
}
