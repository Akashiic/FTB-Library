package dev.ftb.mods.ftblibrary.modern.nbt;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagEnd;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;

/**
 * DataFixerUpper {@link DynamicOps} over 1.7.10 NBT, with the behaviour of modern {@code NbtOps}: booleans are
 * bytes, a list whose elements have different types stores each one in a compound under the empty key, and
 * compounds only take string keys.
 * <p>
 * 1.7.10 has no long array tag: {@link #createLongList} writes a list of longs, which {@link #getLongStream} reads
 * back.
 */
public final class NbtOps implements DynamicOps<NBTBase> {

    public static final NbtOps INSTANCE = new NbtOps();

    private static final String WRAPPER_MARKER = "";

    private NbtOps() {}

    @Override
    public NBTBase empty() {
        return new NBTTagEnd();
    }

    @Override
    public NBTBase emptyMap() {
        return new NBTTagCompound();
    }

    @Override
    public NBTBase emptyList() {
        return new NBTTagList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <U> U convertTo(DynamicOps<U> ops, NBTBase tag) {
        if (tag == null) {
            return ops.empty();
        }
        switch (tag.getId()) {
            case 0:
                return ops.empty();
            case 1:
                return ops.createByte(((NBTBase.NBTPrimitive) tag).func_150290_f());
            case 2:
                return ops.createShort(((NBTBase.NBTPrimitive) tag).func_150289_e());
            case 3:
                return ops.createInt(((NBTBase.NBTPrimitive) tag).func_150287_d());
            case 4:
                return ops.createLong(((NBTBase.NBTPrimitive) tag).func_150291_c());
            case 5:
                return ops.createFloat(((NBTBase.NBTPrimitive) tag).func_150288_h());
            case 6:
                return ops.createDouble(((NBTBase.NBTPrimitive) tag).func_150286_g());
            case 7:
                return ops.createByteList(ByteBuffer.wrap(((NBTTagByteArray) tag).func_150292_c()));
            case 8:
                return ops.createString(((NBTTagString) tag).func_150285_a_());
            case 9:
                return convertList(ops, tag);
            case 10:
                return convertMap(ops, tag);
            case 11:
                return ops.createIntList(IntStream.of(((NBTTagIntArray) tag).func_150302_c()));
            default:
                throw new IllegalStateException("Unknown tag type: " + tag);
        }
    }

    @Override
    public DataResult<Number> getNumberValue(NBTBase tag) {
        if (tag instanceof NBTBase.NBTPrimitive primitive) {
            switch (tag.getId()) {
                case 1:
                    return DataResult.success(primitive.func_150290_f());
                case 2:
                    return DataResult.success(primitive.func_150289_e());
                case 3:
                    return DataResult.success(primitive.func_150287_d());
                case 4:
                    return DataResult.success(primitive.func_150291_c());
                case 5:
                    return DataResult.success(primitive.func_150288_h());
                case 6:
                    return DataResult.success(primitive.func_150286_g());
                default:
                    break;
            }
        }
        return DataResult.error(() -> "Not a number: " + tag);
    }

    @Override
    public NBTBase createNumeric(Number number) {
        return new NBTTagDouble(number.doubleValue());
    }

    @Override
    public NBTBase createByte(byte value) {
        return new NBTTagByte(value);
    }

    @Override
    public NBTBase createShort(short value) {
        return new NBTTagShort(value);
    }

    @Override
    public NBTBase createInt(int value) {
        return new NBTTagInt(value);
    }

    @Override
    public NBTBase createLong(long value) {
        return new NBTTagLong(value);
    }

    @Override
    public NBTBase createFloat(float value) {
        return new NBTTagFloat(value);
    }

    @Override
    public NBTBase createDouble(double value) {
        return new NBTTagDouble(value);
    }

    @Override
    public DataResult<Boolean> getBooleanValue(NBTBase tag) {
        if (tag instanceof NBTBase.NBTPrimitive primitive) {
            return DataResult.success(primitive.func_150290_f() != 0);
        }
        return DataResult.error(() -> "Not a boolean: " + tag);
    }

    @Override
    public NBTBase createBoolean(boolean value) {
        return new NBTTagByte((byte) (value ? 1 : 0));
    }

    @Override
    public DataResult<String> getStringValue(NBTBase tag) {
        return tag instanceof NBTTagString string ? DataResult.success(string.func_150285_a_())
            : DataResult.error(() -> "Not a string: " + tag);
    }

    @Override
    public NBTBase createString(String value) {
        return new NBTTagString(value);
    }

    // ---- lists ----------------------------------------------------------------------------------------------------

    @Override
    public DataResult<NBTBase> mergeToList(NBTBase list, NBTBase value) {
        List<NBTBase> elements = new ArrayList<>();
        if (!collectList(list, elements)) {
            return DataResult.error(() -> "mergeToList called with not a list: " + list, list);
        }
        elements.add(value);
        return DataResult.success(buildList(elements));
    }

    @Override
    public DataResult<NBTBase> mergeToList(NBTBase list, List<NBTBase> values) {
        List<NBTBase> elements = new ArrayList<>();
        if (!collectList(list, elements)) {
            return DataResult.error(() -> "mergeToList called with not a list: " + list, list);
        }
        elements.addAll(values);
        return DataResult.success(buildList(elements));
    }

    @Override
    public DataResult<Stream<NBTBase>> getStream(NBTBase tag) {
        List<NBTBase> elements = new ArrayList<>();
        return collectList(tag, elements) ? DataResult.success(elements.stream())
            : DataResult.error(() -> "Not a list: " + tag);
    }

    @Override
    public DataResult<Consumer<Consumer<NBTBase>>> getList(NBTBase tag) {
        List<NBTBase> elements = new ArrayList<>();
        return collectList(tag, elements) ? DataResult.success(elements::forEach)
            : DataResult.error(() -> "Not a list: " + tag);
    }

    @Override
    public NBTBase createList(Stream<NBTBase> input) {
        List<NBTBase> elements = new ArrayList<>();
        input.forEach(elements::add);
        return buildList(elements);
    }

    @Override
    public DataResult<ByteBuffer> getByteBuffer(NBTBase tag) {
        if (tag instanceof NBTTagByteArray array) {
            return DataResult.success(ByteBuffer.wrap(array.func_150292_c()));
        }
        return DynamicOps.super.getByteBuffer(tag);
    }

    @Override
    public NBTBase createByteList(ByteBuffer input) {
        ByteBuffer copy = input.duplicate();
        copy.clear();
        byte[] bytes = new byte[input.capacity()];
        copy.get(bytes);
        return new NBTTagByteArray(bytes);
    }

    @Override
    public DataResult<IntStream> getIntStream(NBTBase tag) {
        if (tag instanceof NBTTagIntArray array) {
            return DataResult.success(IntStream.of(array.func_150302_c()));
        }
        return DynamicOps.super.getIntStream(tag);
    }

    @Override
    public NBTBase createIntList(IntStream input) {
        return new NBTTagIntArray(input.toArray());
    }

    @Override
    public NBTBase createLongList(LongStream input) {
        NBTTagList list = new NBTTagList();
        input.forEach(value -> list.appendTag(new NBTTagLong(value)));
        return list;
    }

    // ---- maps -----------------------------------------------------------------------------------------------------

    @Override
    public DataResult<NBTBase> mergeToMap(NBTBase map, NBTBase key, NBTBase value) {
        if (!(map instanceof NBTTagCompound) && !isEmptyTag(map)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        }
        if (!(key instanceof NBTTagString keyString)) {
            return DataResult.error(() -> "key is not a string: " + key, map);
        }
        NBTTagCompound result = map instanceof NBTTagCompound compound ? (NBTTagCompound) compound.copy()
            : new NBTTagCompound();
        result.setTag(keyString.func_150285_a_(), value);
        return DataResult.success(result);
    }

    @Override
    public DataResult<NBTBase> mergeToMap(NBTBase map, MapLike<NBTBase> values) {
        if (!(map instanceof NBTTagCompound) && !isEmptyTag(map)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        }
        NBTTagCompound result = map instanceof NBTTagCompound compound ? (NBTTagCompound) compound.copy()
            : new NBTTagCompound();
        List<NBTBase> badKeys = new ArrayList<>();
        values.entries()
            .forEach(pair -> {
                if (pair.getFirst() instanceof NBTTagString keyString) {
                    result.setTag(keyString.func_150285_a_(), pair.getSecond());
                } else {
                    badKeys.add(pair.getFirst());
                }
            });
        return badKeys.isEmpty() ? DataResult.success(result)
            : DataResult.error(() -> "some keys are not strings: " + badKeys, result);
    }

    @Override
    public DataResult<NBTBase> mergeToMap(NBTBase map, Map<NBTBase, NBTBase> values) {
        return mergeToMap(map, MapLike.forMap(values, this));
    }

    @Override
    public DataResult<Stream<Pair<NBTBase, NBTBase>>> getMapValues(NBTBase tag) {
        if (!(tag instanceof NBTTagCompound compound)) {
            return DataResult.error(() -> "Not a map: " + tag);
        }
        List<Pair<NBTBase, NBTBase>> pairs = new ArrayList<>();
        for (String key : keys(compound)) {
            pairs.add(Pair.of(createString(key), compound.getTag(key)));
        }
        return DataResult.success(pairs.stream());
    }

    @Override
    public DataResult<Consumer<BiConsumer<NBTBase, NBTBase>>> getMapEntries(NBTBase tag) {
        if (!(tag instanceof NBTTagCompound compound)) {
            return DataResult.error(() -> "Not a map: " + tag);
        }
        return DataResult.success(consumer -> {
            for (String key : keys(compound)) {
                consumer.accept(createString(key), compound.getTag(key));
            }
        });
    }

    @Override
    public DataResult<MapLike<NBTBase>> getMap(NBTBase tag) {
        if (!(tag instanceof NBTTagCompound compound)) {
            return DataResult.error(() -> "Not a map: " + tag);
        }
        return DataResult.success(new MapLike<>() {

            @Override
            public NBTBase get(NBTBase key) {
                return key instanceof NBTTagString string ? compound.getTag(string.func_150285_a_()) : null;
            }

            @Override
            public NBTBase get(String key) {
                return compound.getTag(key);
            }

            @Override
            public Stream<Pair<NBTBase, NBTBase>> entries() {
                List<Pair<NBTBase, NBTBase>> pairs = new ArrayList<>();
                for (String key : keys(compound)) {
                    pairs.add(Pair.of(createString(key), compound.getTag(key)));
                }
                return pairs.stream();
            }

            @Override
            public String toString() {
                return "MapLike[" + compound + "]";
            }
        });
    }

    @Override
    public NBTBase createMap(Stream<Pair<NBTBase, NBTBase>> map) {
        NBTTagCompound compound = new NBTTagCompound();
        map.forEach(pair -> {
            if (!(pair.getFirst() instanceof NBTTagString key)) {
                throw new IllegalArgumentException("Key is not a string: " + pair.getFirst());
            }
            compound.setTag(key.func_150285_a_(), pair.getSecond());
        });
        return compound;
    }

    @Override
    public NBTBase remove(NBTBase input, String key) {
        if (input instanceof NBTTagCompound compound) {
            NBTTagCompound copy = (NBTTagCompound) compound.copy();
            copy.removeTag(key);
            return copy;
        }
        return input;
    }

    @Override
    public String toString() {
        return "NBT";
    }

    // ---- helpers --------------------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static List<String> keys(NBTTagCompound compound) {
        return new ArrayList<>((java.util.Set<String>) compound.func_150296_c());
    }

    private static boolean isEmptyTag(NBTBase tag) {
        return tag == null || tag.getId() == 0;
    }

    /** Elements of a list-like tag, unwrapping the compounds that hold mixed-type elements. */
    @SuppressWarnings("unchecked")
    private static boolean collectList(NBTBase tag, List<NBTBase> out) {
        if (isEmptyTag(tag)) {
            return true;
        }
        if (tag instanceof NBTTagList list) {
            for (NBTBase element : (List<NBTBase>) list.tagList) {
                out.add(unwrap(element));
            }
            return true;
        }
        if (tag instanceof NBTTagByteArray array) {
            for (byte b : array.func_150292_c()) {
                out.add(new NBTTagByte(b));
            }
            return true;
        }
        if (tag instanceof NBTTagIntArray array) {
            for (int i : array.func_150302_c()) {
                out.add(new NBTTagInt(i));
            }
            return true;
        }
        return false;
    }

    private static NBTBase unwrap(NBTBase element) {
        if (element instanceof NBTTagCompound compound && compound.func_150296_c()
            .size() == 1 && compound.hasKey(WRAPPER_MARKER)) {
            return compound.getTag(WRAPPER_MARKER);
        }
        return element;
    }

    private static NBTBase buildList(List<NBTBase> elements) {
        NBTTagList list = new NBTTagList();
        if (elements.isEmpty()) {
            return list;
        }
        byte type = elements.get(0)
            .getId();
        boolean mixed = false;
        for (NBTBase element : elements) {
            if (element.getId() != type) {
                mixed = true;
                break;
            }
        }
        for (NBTBase element : elements) {
            if (mixed || (type == 10 && needsWrapping(element))) {
                NBTTagCompound wrapper = new NBTTagCompound();
                wrapper.setTag(WRAPPER_MARKER, element);
                list.appendTag(wrapper);
            } else {
                list.appendTag(element);
            }
        }
        return list;
    }

    /** A real compound that looks like a wrapper must itself be wrapped, or reading would unwrap it. */
    private static boolean needsWrapping(NBTBase element) {
        return element instanceof NBTTagCompound compound && compound.func_150296_c()
            .size() == 1 && compound.hasKey(WRAPPER_MARKER);
    }
}
