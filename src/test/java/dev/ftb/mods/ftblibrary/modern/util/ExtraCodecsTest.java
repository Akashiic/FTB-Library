package dev.ftb.mods.ftblibrary.modern.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

class ExtraCodecsTest {

    private static final Codec<List<String>> CODEC = ExtraCodecs.compactListCodec(Codec.STRING);

    private static JsonElement encode(List<String> list) {
        return CODEC.encodeStart(JsonOps.INSTANCE, list)
            .getOrThrow();
    }

    private static List<String> decode(String json) {
        return CODEC.parse(JsonOps.INSTANCE, new JsonParser().parse(json))
            .getOrThrow();
    }

    @Test
    void singleElementIsWrittenBare() {
        assertEquals("\"a\"", encode(Collections.singletonList("a")).toString());
        assertEquals("[\"a\",\"b\"]", encode(Arrays.asList("a", "b")).toString());
        assertEquals("[]", encode(Collections.emptyList()).toString());
    }

    @Test
    void readsBothForms() {
        assertEquals(Collections.singletonList("a"), decode("\"a\""));
        assertEquals(Arrays.asList("a", "b"), decode("[\"a\",\"b\"]"));
    }
}
