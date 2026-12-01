package dev.ftb.mods.ftblibrary.modern.core;

import net.minecraft.entity.Entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.ftb.mods.ftblibrary.modern.core.registries.Registries;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.resources.ResourceKey;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;

/** The modern {@code GlobalPos}: a block position in a dimension. */
public record GlobalPos(ResourceKey<Level> dimension, BlockPos pos) {

    public static final Codec<GlobalPos> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            ResourceKey.codec(Registries.DIMENSION)
                .fieldOf("dimension")
                .forGetter(GlobalPos::dimension),
            BlockPos.CODEC.fieldOf("pos")
                .forGetter(GlobalPos::pos))
            .apply(i, GlobalPos::new));

    public static final StreamCodec<FriendlyByteBuf, GlobalPos> STREAM_CODEC = StreamCodec.composite(
        ResourceKey.streamCodec(Registries.DIMENSION),
        GlobalPos::dimension,
        BlockPos.STREAM_CODEC,
        GlobalPos::pos,
        GlobalPos::new);

    public static GlobalPos of(ResourceKey<Level> dimension, BlockPos pos) {
        return new GlobalPos(dimension, pos);
    }

    public static GlobalPos of(Entity entity) {
        return new GlobalPos(Level.dimension(entity.worldObj), BlockPos.of(entity));
    }
}
