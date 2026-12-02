package dev.ftb.mods.ftblibrary.modern.network;

import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntFunction;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.modern.network.codec.StreamDecoder;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamEncoder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;

/**
 * The modern {@code FriendlyByteBuf} (MC 26.1) over 1.7.10's {@link PacketBuffer}: the method names the upstream
 * packet code calls, with the modern wire format (var-int lengths, UTF-8 strings, uncompressed NBT).
 */
public class FriendlyByteBuf extends PacketBuffer {

    public static final int MAX_STRING_LENGTH = Short.MAX_VALUE;
    /** Same limit as modern {@code NbtAccounter.create(2097152)} for network NBT. */
    private static final long MAX_NBT_BYTES = 2_097_152L;

    public FriendlyByteBuf(ByteBuf source) {
        super(source);
    }

    public static FriendlyByteBuf wrap(ByteBuf buf) {
        return buf instanceof FriendlyByteBuf friendly ? friendly : new FriendlyByteBuf(buf);
    }

    // ---- var-ints -------------------------------------------------------------------------------------------------

    public int readVarInt() {
        int value = 0;
        int position = 0;
        byte b;
        do {
            b = readByte();
            value |= (b & 0x7F) << position++ * 7;
            if (position > 5) {
                throw new DecoderException("VarInt too big");
            }
        } while ((b & 0x80) == 0x80);
        return value;
    }

    public FriendlyByteBuf writeVarInt(int value) {
        while ((value & -128) != 0) {
            writeByte(value & 0x7F | 0x80);
            value >>>= 7;
        }
        writeByte(value);
        return this;
    }

    public long readVarLong() {
        long value = 0L;
        int position = 0;
        byte b;
        do {
            b = readByte();
            value |= (long) (b & 0x7F) << position++ * 7;
            if (position > 10) {
                throw new DecoderException("VarLong too big");
            }
        } while ((b & 0x80) == 0x80);
        return value;
    }

    public FriendlyByteBuf writeVarLong(long value) {
        while ((value & -128L) != 0L) {
            writeByte((int) (value & 0x7FL) | 0x80);
            value >>>= 7;
        }
        writeByte((int) value);
        return this;
    }

    // ---- strings, ids, enums, uuids -------------------------------------------------------------------------------

    public String readUtf() {
        return readUtf(MAX_STRING_LENGTH);
    }

    public String readUtf(int maxLength) {
        int maxBytes = maxLength * 3;
        int length = readVarInt();
        if (length > maxBytes) {
            throw new DecoderException(
                "The received encoded string buffer length is longer than maximum allowed (" + length
                    + " > "
                    + maxBytes
                    + ")");
        }
        if (length < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        }
        byte[] bytes = new byte[length];
        readBytes(bytes);
        String string = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        if (string.length() > maxLength) {
            throw new DecoderException(
                "The received string length is longer than maximum allowed (" + string.length()
                    + " > "
                    + maxLength
                    + ")");
        }
        return string;
    }

    public FriendlyByteBuf writeUtf(String string) {
        return writeUtf(string, MAX_STRING_LENGTH);
    }

    public FriendlyByteBuf writeUtf(String string, int maxLength) {
        if (string.length() > maxLength) {
            throw new EncoderException(
                "String too big (was " + string.length() + " characters, max " + maxLength + ")");
        }
        byte[] bytes = string.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        writeVarInt(bytes.length);
        writeBytes(bytes);
        return this;
    }

    public ResourceLocation readIdentifier() {
        return new ResourceLocation(readUtf());
    }

    public FriendlyByteBuf writeIdentifier(ResourceLocation id) {
        return writeUtf(id.toString());
    }

    public <T extends Enum<T>> T readEnum(Class<T> enumClass) {
        return enumClass.getEnumConstants()[readVarInt()];
    }

    public FriendlyByteBuf writeEnum(Enum<?> value) {
        return writeVarInt(value.ordinal());
    }

    public UUID readUUID() {
        return new UUID(readLong(), readLong());
    }

    public FriendlyByteBuf writeUUID(UUID uuid) {
        writeLong(uuid.getMostSignificantBits());
        writeLong(uuid.getLeastSignificantBits());
        return this;
    }

    public byte[] readByteArray() {
        return readByteArray(readableBytes());
    }

    public byte[] readByteArray(int maxLength) {
        int length = readVarInt();
        if (length > maxLength) {
            throw new DecoderException("ByteArray with size " + length + " is bigger than allowed " + maxLength);
        }
        byte[] bytes = new byte[length];
        readBytes(bytes);
        return bytes;
    }

    public FriendlyByteBuf writeByteArray(byte[] bytes) {
        writeVarInt(bytes.length);
        writeBytes(bytes);
        return this;
    }

    public BitSet readBitSet() {
        long[] words = new long[readVarInt()];
        for (int i = 0; i < words.length; i++) {
            words[i] = readLong();
        }
        return BitSet.valueOf(words);
    }

    public FriendlyByteBuf writeBitSet(BitSet bits) {
        long[] words = bits.toLongArray();
        writeVarInt(words.length);
        for (long word : words) {
            writeLong(word);
        }
        return this;
    }

    // ---- NBT ------------------------------------------------------------------------------------------------------

    /** Uncompressed NBT after a presence byte; {@code null} is written as absent. */
    public FriendlyByteBuf writeNbt(NBTTagCompound tag) {
        if (tag == null) {
            writeByte(0);
            return this;
        }
        writeByte(1);
        try {
            CompressedStreamTools.write(tag, new ByteBufOutputStream(this));
        } catch (IOException e) {
            throw new EncoderException("Failed to write NBT", e);
        }
        return this;
    }

    public NBTTagCompound readNbt() {
        if (readByte() == 0) {
            return null;
        }
        try {
            return CompressedStreamTools.func_152456_a(new ByteBufInputStream(this), new NBTSizeTracker(MAX_NBT_BYTES));
        } catch (IOException e) {
            throw new DecoderException("Failed to read NBT", e);
        }
    }

    // ---- containers -----------------------------------------------------------------------------------------------

    public <T, C extends Collection<T>> C readCollection(IntFunction<C> factory,
        StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        int size = readVarInt();
        C collection = factory.apply(size);
        for (int i = 0; i < size; i++) {
            collection.add(decoder.decode(this));
        }
        return collection;
    }

    public <T> void writeCollection(Collection<T> collection, StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeVarInt(collection.size());
        for (T element : collection) {
            encoder.encode(this, element);
        }
    }

    public <T> List<T> readList(StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return readCollection(ArrayList::new, decoder);
    }

    public <K, V, M extends Map<K, V>> M readMap(IntFunction<M> factory, StreamDecoder<? super FriendlyByteBuf, K> keys,
        StreamDecoder<? super FriendlyByteBuf, V> values) {
        int size = readVarInt();
        M map = factory.apply(size);
        for (int i = 0; i < size; i++) {
            K key = keys.decode(this);
            map.put(key, values.decode(this));
        }
        return map;
    }

    public <K, V> Map<K, V> readMap(StreamDecoder<? super FriendlyByteBuf, K> keys,
        StreamDecoder<? super FriendlyByteBuf, V> values) {
        return readMap(HashMap::new, keys, values);
    }

    public <K, V> void writeMap(Map<K, V> map, StreamEncoder<? super FriendlyByteBuf, K> keys,
        StreamEncoder<? super FriendlyByteBuf, V> values) {
        writeVarInt(map.size());
        map.forEach((key, value) -> {
            keys.encode(this, key);
            values.encode(this, value);
        });
    }

    public <T> T readNullable(StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return readBoolean() ? decoder.decode(this) : null;
    }

    public <T> void writeNullable(T value, StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeBoolean(value != null);
        if (value != null) {
            encoder.encode(this, value);
        }
    }

    public <T> Optional<T> readOptional(StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return Optional.ofNullable(readNullable(decoder));
    }

    public <T> void writeOptional(Optional<T> value, StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeNullable(value.orElse(null), encoder);
    }
}
