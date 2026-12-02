package dev.ftb.mods.ftblibrary.modern.util;

import java.util.UUID;

/** Mojang's {@code com.mojang.util.UndashedUuid} (authlib 4+), which 1.7.10's authlib does not have. */
public final class UndashedUuid {

    private UndashedUuid() {}

    public static String toString(UUID uuid) {
        return uuid.toString()
            .replace("-", "");
    }

    public static UUID fromString(String undashed) {
        if (undashed.length() != 32) {
            throw new IllegalArgumentException("Invalid undashed UUID: " + undashed);
        }
        return UUID.fromString(undashed.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
    }
}
