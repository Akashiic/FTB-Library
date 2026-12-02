package dev.ftb.mods.ftblibrary.modern.util;

import java.util.Collections;
import java.util.List;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;

/** The parts of modern {@code ExtraCodecs} (MC 26.1) the FTB mods use. */
public final class ExtraCodecs {

    /** Any data, as a JSON element. */
    public static final Codec<JsonElement> JSON = Codec.PASSTHROUGH.xmap(
        dynamic -> dynamic.convert(JsonOps.INSTANCE)
            .getValue(),
        json -> new Dynamic<>(JsonOps.INSTANCE, json));

    /** A list written as a bare element when it holds exactly one, read from either form. */
    public static <E> Codec<List<E>> compactListCodec(Codec<E> elementCodec) {
        return compactListCodec(elementCodec, elementCodec.listOf());
    }

    public static <E> Codec<List<E>> compactListCodec(Codec<E> elementCodec, Codec<List<E>> listCodec) {
        return Codec.either(listCodec, elementCodec)
            .xmap(
                either -> either.map(list -> list, Collections::singletonList),
                list -> list.size() == 1 ? Either.right(list.get(0)) : Either.left(list));
    }

    private ExtraCodecs() {}
}
