package dev.ftb.mods.ftblibrary.modern.network.codec;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;

import dev.ftb.mods.ftblibrary.modern.nbt.NbtOps;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;

/** The modern {@code ByteBufCodecs} (MC 26.1), with the same wire format. */
public interface ByteBufCodecs {

    int MAX_INITIAL_COLLECTION_SIZE = 65536;

    StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((buf, v) -> buf.writeByte(v), ByteBuf::readByte);
    StreamCodec<ByteBuf, Short> SHORT = StreamCodec.of((buf, v) -> buf.writeShort(v), ByteBuf::readShort);
    StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of(
        (buf, v) -> FriendlyByteBuf.wrap(buf)
            .writeVarInt(v),
        buf -> FriendlyByteBuf.wrap(buf)
            .readVarInt());
    StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
    StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of(
        (buf, v) -> FriendlyByteBuf.wrap(buf)
            .writeVarLong(v),
        buf -> FriendlyByteBuf.wrap(buf)
            .readVarLong());
    StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = StreamCodec.of(
        (buf, v) -> FriendlyByteBuf.wrap(buf)
            .writeByteArray(v),
        buf -> FriendlyByteBuf.wrap(buf)
            .readByteArray());
    StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(FriendlyByteBuf.MAX_STRING_LENGTH);
    StreamCodec<ByteBuf, UUID> UUID = StreamCodec.of(
        (buf, v) -> FriendlyByteBuf.wrap(buf)
            .writeUUID(v),
        buf -> FriendlyByteBuf.wrap(buf)
            .readUUID());
    /** {@code null} round-trips; upstream never sends a null compound through it. */
    StreamCodec<ByteBuf, NBTTagCompound> COMPOUND_TAG = StreamCodec.of(
        (buf, v) -> FriendlyByteBuf.wrap(buf)
            .writeNbt(v),
        buf -> FriendlyByteBuf.wrap(buf)
            .readNbt());
    StreamCodec<ByteBuf, Optional<NBTTagCompound>> OPTIONAL_COMPOUND_TAG = COMPOUND_TAG
        .map(Optional::ofNullable, o -> o.orElse(null));
    /** Id and name only: 1.7.10 sends no profile properties for this use. */
    StreamCodec<ByteBuf, GameProfile> GAME_PROFILE = StreamCodec
        .composite(UUID, GameProfile::getId, stringUtf8(16), GameProfile::getName, GameProfile::new);

    static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return StreamCodec.of(
            (buf, v) -> FriendlyByteBuf.wrap(buf)
                .writeUtf(v, maxLength),
            buf -> FriendlyByteBuf.wrap(buf)
                .readUtf(maxLength));
    }

    static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<? super B, V> codec) {
        return StreamCodec.of((buf, value) -> {
            if (value.isPresent()) {
                buf.writeBoolean(true);
                codec.encode(buf, value.get());
            } else {
                buf.writeBoolean(false);
            }
        }, buf -> buf.readBoolean() ? Optional.of(codec.decode(buf)) : Optional.empty());
    }

    static int readCount(ByteBuf buf, int maxSize) {
        int count = FriendlyByteBuf.wrap(buf)
            .readVarInt();
        if (count > maxSize) {
            throw new DecoderException(count + " elements exceeded max size of: " + maxSize);
        }
        return count;
    }

    static void writeCount(ByteBuf buf, int count, int maxSize) {
        if (count > maxSize) {
            throw new EncoderException(count + " elements exceeded max size of: " + maxSize);
        }
        FriendlyByteBuf.wrap(buf)
            .writeVarInt(count);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory,
        StreamCodec<? super B, V> elementCodec) {
        return collection(factory, elementCodec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory,
        StreamCodec<? super B, V> elementCodec, int maxSize) {
        return StreamCodec.of((buf, collection) -> {
            writeCount(buf, collection.size(), maxSize);
            for (V element : collection) {
                elementCodec.encode(buf, element);
            }
        }, buf -> {
            int count = readCount(buf, maxSize);
            C collection = factory.apply(Math.min(count, MAX_INITIAL_COLLECTION_SIZE));
            for (int i = 0; i < count; i++) {
                collection.add(elementCodec.decode(buf));
            }
            return collection;
        });
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(
        IntFunction<C> factory) {
        return codec -> collection(factory, codec);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return codec -> collection(java.util.ArrayList::new, codec);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return codec -> collection(java.util.ArrayList::new, codec, maxSize);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory,
        StreamCodec<? super B, K> keyCodec, StreamCodec<? super B, V> valueCodec) {
        return map(factory, keyCodec, valueCodec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory,
        StreamCodec<? super B, K> keyCodec, StreamCodec<? super B, V> valueCodec, int maxSize) {
        return StreamCodec.of((buf, map) -> {
            writeCount(buf, map.size(), maxSize);
            map.forEach((k, v) -> {
                keyCodec.encode(buf, k);
                valueCodec.encode(buf, v);
            });
        }, buf -> {
            int count = readCount(buf, maxSize);
            M map = factory.apply(Math.min(count, MAX_INITIAL_COLLECTION_SIZE));
            for (int i = 0; i < count; i++) {
                K key = keyCodec.decode(buf);
                map.put(key, valueCodec.decode(buf));
            }
            return map;
        });
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> byId, ToIntFunction<T> toId) {
        return StreamCodec.of(
            (buf, v) -> FriendlyByteBuf.wrap(buf)
                .writeVarInt(toId.applyAsInt(v)),
            buf -> byId.apply(
                FriendlyByteBuf.wrap(buf)
                    .readVarInt()));
    }

    /** A DFU codec sent as NBT, as modern {@code ByteBufCodecs.fromCodec} does with {@code NbtOps}. */
    static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> codec) {
        return StreamCodec.of((buf, value) -> {
            NBTBase tag = codec.encodeStart(NbtOps.INSTANCE, value)
                .getOrThrow(msg -> new EncoderException("Failed to encode: " + msg + " " + value));
            NBTTagCompound wrapper = new NBTTagCompound();
            wrapper.setTag("v", tag);
            FriendlyByteBuf.wrap(buf)
                .writeNbt(wrapper);
        }, buf -> {
            NBTTagCompound wrapper = FriendlyByteBuf.wrap(buf)
                .readNbt();
            NBTBase tag = wrapper == null ? null : wrapper.getTag("v");
            return codec.parse(NbtOps.INSTANCE, tag)
                .getOrThrow(msg -> new DecoderException("Failed to decode: " + msg + " " + wrapper));
        });
    }

    /** No registries in 1.7.10: the same as {@link #fromCodec}. */
    static <T> StreamCodec<ByteBuf, T> fromCodecWithRegistries(Codec<T> codec) {
        return fromCodec(codec);
    }
}
