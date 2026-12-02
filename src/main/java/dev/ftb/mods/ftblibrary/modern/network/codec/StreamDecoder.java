package dev.ftb.mods.ftblibrary.modern.network.codec;

/** Modern {@code StreamDecoder} (MC 26.1). */
@FunctionalInterface
public interface StreamDecoder<I, T> {

    T decode(I buf);
}
