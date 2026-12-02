package dev.ftb.mods.ftblibrary.modern.core.registries;

import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.modern.resources.ResourceKey;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;

/** The registry keys of modern {@code Registries} (MC 26.1) that the FTB mods use. */
public final class Registries {

    public static final ResourceKey<ResourceKey.Registry<Level>> DIMENSION = ResourceKey
        .createRegistryKey(new ResourceLocation("minecraft", "dimension"));

    private Registries() {}
}
