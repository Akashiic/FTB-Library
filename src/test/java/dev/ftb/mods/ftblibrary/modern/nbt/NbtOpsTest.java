package dev.ftb.mods.ftblibrary.modern.nbt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

class NbtOpsTest {

    record Sample(String name, int count, boolean flag, List<String> tags, Map<String, Long> times,
        Optional<Double> ratio) {

        static final Codec<Sample> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                Codec.STRING.fieldOf("name")
                    .forGetter(Sample::name),
                Codec.INT.fieldOf("count")
                    .forGetter(Sample::count),
                Codec.BOOL.optionalFieldOf("flag", false)
                    .forGetter(Sample::flag),
                Codec.STRING.listOf()
                    .fieldOf("tags")
                    .forGetter(Sample::tags),
                Codec.unboundedMap(Codec.STRING, Codec.LONG)
                    .fieldOf("times")
                    .forGetter(Sample::times),
                Codec.DOUBLE.optionalFieldOf("ratio")
                    .forGetter(Sample::ratio))
                .apply(i, Sample::new));
    }

    private static <T> T roundTrip(Codec<T> codec, T value) {
        NBTBase tag = codec.encodeStart(NbtOps.INSTANCE, value)
            .getOrThrow();
        return codec.parse(NbtOps.INSTANCE, tag)
            .getOrThrow();
    }

    @Test
    void recordRoundTrips() {
        Sample sample = new Sample("team", 3, true, List.of("a", "b"), Map.of("x", 5L, "y", -2L), Optional.of(0.5));
        assertEquals(sample, roundTrip(Sample.CODEC, sample));
        Sample bare = new Sample("t", 0, false, List.of(), Map.of(), Optional.empty());
        assertEquals(bare, roundTrip(Sample.CODEC, bare));
    }

    @Test
    void booleansAreBytes() {
        NBTBase tag = Codec.BOOL.encodeStart(NbtOps.INSTANCE, true)
            .getOrThrow();
        assertInstanceOf(NBTTagByte.class, tag);
        assertEquals(
            true,
            Codec.BOOL.parse(NbtOps.INSTANCE, new NBTTagByte((byte) 1))
                .getOrThrow());
    }

    @Test
    void mixedListsAreWrappedAndUnwrapped() {
        Codec<Either<Integer, String>> codec = Codec.either(Codec.INT, Codec.STRING);
        List<Either<Integer, String>> values = List.of(Either.left(1), Either.right("two"), Either.left(3));
        NBTBase tag = codec.listOf()
            .encodeStart(NbtOps.INSTANCE, values)
            .getOrThrow();
        NBTTagList list = assertInstanceOf(NBTTagList.class, tag);
        assertEquals(10, list.func_150303_d(), "mixed elements are stored as compounds");
        assertEquals(
            values,
            codec.listOf()
                .parse(NbtOps.INSTANCE, tag)
                .getOrThrow());
    }

    @Test
    void compoundThatLooksLikeAWrapperSurvives() {
        Codec<Map<String, Integer>> codec = Codec.unboundedMap(Codec.STRING, Codec.INT);
        List<Map<String, Integer>> values = List.of(Map.of("", 7), Map.of("a", 1));
        assertEquals(values, roundTrip(codec.listOf(), values));
    }

    @Test
    void longListsRoundTripWithoutLongArrays() {
        Codec<java.util.stream.LongStream> codec = Codec.LONG_STREAM;
        long[] values = { 1L, Long.MAX_VALUE, -9L };
        NBTBase tag = codec.encodeStart(NbtOps.INSTANCE, java.util.stream.LongStream.of(values))
            .getOrThrow();
        assertEquals(9, tag.getId());
        assertEquals(
            List.of(1L, Long.MAX_VALUE, -9L),
            codec.parse(NbtOps.INSTANCE, tag)
                .getOrThrow()
                .boxed()
                .toList());
    }

    @Test
    void convertsToJsonAndBack() {
        Sample sample = new Sample("json", 1, true, List.of("z"), Map.of("k", 9L), Optional.empty());
        NBTBase tag = Sample.CODEC.encodeStart(NbtOps.INSTANCE, sample)
            .getOrThrow();
        JsonElement json = NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, tag);
        assertTrue(json.isJsonObject());
        NBTBase back = JsonOps.INSTANCE.convertTo(NbtOps.INSTANCE, json);
        assertInstanceOf(NBTTagCompound.class, back);
        assertEquals("json", ((NBTTagCompound) back).getString("name"));
    }
}
