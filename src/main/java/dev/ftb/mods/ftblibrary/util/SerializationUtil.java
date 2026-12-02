package dev.ftb.mods.ftblibrary.util;

import java.util.Optional;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.ComponentSerialization;

/** Components as JSON strings. 1.7.10 has no registry access to pass along, so upstream's provider argument is gone. */
public class SerializationUtil {

    public static Optional<String> serializeComponent(Component component) {
        return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component)
            .result()
            .map(JsonElement::toString);
    }

    public static Optional<Component> deserializeComponent(String string) {
        try {
            JsonElement json = new JsonParser().parse(string);
            return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json)
                .result();
        } catch (JsonSyntaxException ex) {
            return Optional.empty();
        }
    }
}
