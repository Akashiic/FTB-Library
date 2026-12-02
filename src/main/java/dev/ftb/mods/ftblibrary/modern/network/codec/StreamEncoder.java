package dev.ftb.mods.ftblibrary.modern.network.codec;

/** Modern {@code StreamEncoder} (MC 26.1). */
@FunctionalInterface
public interface StreamEncoder<O, T> {

    void encode(O buf, T value);
}
