package dev.ftb.mods.ftblibrary.config.value;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;

public class StringMapValue extends AbstractMapValue<String> {

    public StringMapValue(Config parent, String key, Map<String, String> defaultValue) {
        super(parent, key, defaultValue, Codec.STRING);
        super.set(new HashMap<>(defaultValue));
    }
}
