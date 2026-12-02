package dev.ftb.mods.ftblibrary.modern.resources;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

import com.mojang.serialization.Codec;

import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;

/**
 * The modern {@code ResourceKey} (MC 26.1): an id within a registry, interned so keys compare by identity as well.
 * In 1.7.10 the FTB mods use it for dimensions ({@code ResourceKey<Level>}, see
 * {@link dev.ftb.mods.ftblibrary.modern.world.level.Level}).
 */
public final class ResourceKey<T> {

    private static final Map<String, ResourceKey<?>> VALUES = new ConcurrentHashMap<>();

    private final ResourceLocation registryName;
    private final ResourceLocation identifier;

    private ResourceKey(ResourceLocation registryName, ResourceLocation identifier) {
        this.registryName = registryName;
        this.identifier = identifier;
    }

    @SuppressWarnings("unchecked")
    public static <T> ResourceKey<T> create(ResourceKey<? extends Registry<T>> registry, ResourceLocation id) {
        return (ResourceKey<T>) VALUES
            .computeIfAbsent(registry.identifier + " / " + id, k -> new ResourceKey<>(registry.identifier, id));
    }

    @SuppressWarnings("unchecked")
    public static <T> ResourceKey<Registry<T>> createRegistryKey(ResourceLocation id) {
        return (ResourceKey<Registry<T>>) VALUES.computeIfAbsent(
            "minecraft:root / " + id,
            k -> new ResourceKey<>(new ResourceLocation("minecraft", "root"), id));
    }

    public static <T> Codec<ResourceKey<T>> codec(ResourceKey<? extends Registry<T>> registry) {
        return Identifiers.CODEC.xmap(id -> create(registry, id), ResourceKey::identifier);
    }

    public static <T> StreamCodec<ByteBuf, ResourceKey<T>> streamCodec(ResourceKey<? extends Registry<T>> registry) {
        return Identifiers.STREAM_CODEC.map(id -> create(registry, id), ResourceKey::identifier);
    }

    public ResourceLocation identifier() {
        return identifier;
    }

    /** The older name of {@link #identifier()}. */
    public ResourceLocation location() {
        return identifier;
    }

    public ResourceLocation registry() {
        return registryName;
    }

    public boolean isFor(ResourceKey<? extends Registry<?>> registry) {
        return registryName.equals(registry.identifier());
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ResourceKey<?>other && registryName.equals(other.registryName)
            && identifier.equals(other.identifier));
    }

    @Override
    public int hashCode() {
        return Objects.hash(registryName, identifier);
    }

    @Override
    public String toString() {
        return "ResourceKey[" + registryName + " / " + identifier + "]";
    }

    /** Type tag for registry keys, as modern {@code Registry<T>}; 1.7.10 has no such registries. */
    public interface Registry<T> {
    }
}
