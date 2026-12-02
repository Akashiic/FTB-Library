package dev.ftb.mods.ftblibrary.modern.network.codec;

/** Modern {@code StreamMemberEncoder} (MC 26.1): an encoder written as an instance method of the value. */
@FunctionalInterface
public interface StreamMemberEncoder<O, T> {

    void encode(T value, O buf);
}
