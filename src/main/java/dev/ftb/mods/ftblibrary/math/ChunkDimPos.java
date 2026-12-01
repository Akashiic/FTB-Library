package dev.ftb.mods.ftblibrary.math;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.ftb.mods.ftblibrary.modern.core.BlockPos;
import dev.ftb.mods.ftblibrary.modern.core.registries.Registries;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.resources.ResourceKey;
import dev.ftb.mods.ftblibrary.modern.world.level.ChunkPos;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;

public record ChunkDimPos(ResourceKey<Level> dimension, ChunkPos chunkPos) implements Comparable<ChunkDimPos> {

    public static final Codec<ChunkDimPos> CODEC = RecordCodecBuilder.create(
        builder -> builder.group(
            ResourceKey.codec(Registries.DIMENSION)
                .fieldOf("dimension")
                .forGetter(ChunkDimPos::dimension),
            ChunkPos.CODEC.fieldOf("pos")
                .forGetter(ChunkDimPos::chunkPos))
            .apply(builder, ChunkDimPos::new));

    public static StreamCodec<FriendlyByteBuf, ChunkDimPos> STREAM_CODEC = StreamCodec.composite(
        ResourceKey.streamCodec(Registries.DIMENSION),
        ChunkDimPos::dimension,
        ChunkPos.STREAM_CODEC,
        ChunkDimPos::chunkPos,
        ChunkDimPos::new);

    public ChunkDimPos(ResourceKey<Level> dim, int x, int z) {
        this(dim, new ChunkPos(x, z));
    }

    public ChunkDimPos(World world, BlockPos pos) {
        this(Level.dimension(world), pos.getX() >> 4, pos.getZ() >> 4);
    }

    public ChunkDimPos(Entity entity) {
        this(entity.worldObj, BlockPos.of(entity));
    }

    public int x() {
        return chunkPos.x();
    }

    public int z() {
        return chunkPos.z();
    }

    public ResourceKey<Level> dimension() {
        return dimension;
    }

    @Override
    public int compareTo(ChunkDimPos o) {
        var i = dimension.identifier()
            .toString()
            .compareTo(
                o.dimension.identifier()
                    .toString());
        return i == 0 ? Long.compare(chunkPos.pack(), o.chunkPos.pack()) : i;
    }

    public ChunkDimPos offset(int ox, int oz) {
        return new ChunkDimPos(dimension, x() + ox, z() + oz);
    }
}
