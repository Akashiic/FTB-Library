package dev.ftb.mods.ftblibrary.modern.util;

import com.google.gson.JsonElement;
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

    private ExtraCodecs() {}
}
