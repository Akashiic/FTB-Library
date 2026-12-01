package dev.ftb.mods.ftblibrary.platform;

import java.util.Collection;
import java.util.Optional;

import dev.ftb.mods.ftblibrary.platform.forge.ForgePlatform;
import dev.ftb.mods.ftblibrary.platform.network.Networking;

/**
 * Upstream's loader abstraction; in this port there is one loader, Forge 1.7.10 ({@link ForgePlatform}). Data pack
 * listeners, cross-loader registries and item/fluid transfer are gone (1.7.10 has none of them).
 */
public interface Platform {

    Platform INSTANCE = ForgePlatform.INSTANCE;

    static Platform get() {
        return INSTANCE;
    }

    Env env();

    boolean isDev();

    default boolean isFabric() {
        return false;
    }

    default boolean isNeoForge() {
        return false;
    }

    /** Always true here: the "NeoForge" code paths upstream are the Forge ones. */
    default boolean isForge() {
        return true;
    }

    Optional<Mod> getMod(String modId);

    boolean isModLoaded(String modId);

    Collection<Mod> getMods();

    Misc misc();

    Paths paths();

    Networking networking();
}
