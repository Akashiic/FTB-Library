package dev.ftb.mods.ftblibrary.modern.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.mojang.serialization.Codec;

import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;

class StreamCodecTest {

    record Packet(int id, String name, boolean on, List<Integer> values, Map<String, Long> times,
        Optional<String> note) {

        static final StreamCodec<FriendlyByteBuf, Packet> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            Packet::id,
            ByteBufCodecs.STRING_UTF8,
            Packet::name,
            ByteBufCodecs.BOOL,
            Packet::on,
            ByteBufCodecs.INT.apply(ByteBufCodecs.list()),
            Packet::values,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_LONG),
            Packet::times,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
            Packet::note,
            Packet::new);
    }

    private static <T> T roundTrip(StreamCodec<? super FriendlyByteBuf, T> codec, T value) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buf, value);
        T result = codec.decode(buf);
        assertEquals(0, buf.readableBytes(), "everything written is read back");
        return result;
    }

    @Test
    void compositeRoundTrips() {
        Packet packet = new Packet(
            300,
            "équipe ✓",
            true,
            List.of(1, -2, 3),
            Map.of("a", -1L, "b", Long.MAX_VALUE),
            Optional.of("x"));
        assertEquals(packet, roundTrip(Packet.STREAM_CODEC, packet));
    }

    @Test
    void varIntsMatchTheModernEncoding() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(300);
        assertEquals(2, buf.readableBytes());
        assertEquals((byte) 0xAC, buf.getByte(0));
        assertEquals((byte) 0x02, buf.getByte(1));
        buf.writeVarInt(-1);
        assertEquals(7, buf.readableBytes());
        assertEquals(300, buf.readVarInt());
        assertEquals(-1, buf.readVarInt());
    }

    @Test
    void stringsLongerThanTheLimitAreRefused() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeUtf("abcdef");
        assertThrows(DecoderException.class, () -> buf.readUtf(3));
    }

    @Test
    void nbtAndUuidsRoundTrip() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("k", "v");
        tag.setIntArray("ints", new int[] { 1, 2 });
        NBTTagCompound back = roundTrip(ByteBufCodecs.COMPOUND_TAG, tag);
        assertEquals(tag, back);
        assertNull(roundTrip(ByteBufCodecs.COMPOUND_TAG, null));
        UUID id = UUID.randomUUID();
        assertEquals(id, roundTrip(ByteBufCodecs.UUID, id));
    }

    @Test
    void dfuCodecsTravelAsNbt() {
        StreamCodec<io.netty.buffer.ByteBuf, List<String>> codec = ByteBufCodecs.fromCodec(Codec.STRING.listOf());
        assertEquals(List.of("a", "b"), roundTrip(codec, List.of("a", "b")));
    }

    @Test
    void containerHelpers() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeCollection(List.of("x", "y"), FriendlyByteBuf::writeUtf);
        buf.writeMap(Map.of("k", 4), FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarInt);
        buf.<String>writeNullable(null, FriendlyByteBuf::writeUtf);
        buf.writeEnum(java.util.concurrent.TimeUnit.HOURS);
        assertEquals(List.of("x", "y"), buf.readList(FriendlyByteBuf::readUtf));
        assertEquals(Map.of("k", 4), buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarInt));
        assertNull(buf.readNullable(FriendlyByteBuf::readUtf));
        assertEquals(java.util.concurrent.TimeUnit.HOURS, buf.readEnum(java.util.concurrent.TimeUnit.class));
    }
}
