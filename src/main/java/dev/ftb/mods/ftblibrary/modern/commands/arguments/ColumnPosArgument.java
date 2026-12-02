package dev.ftb.mods.ftblibrary.modern.commands.arguments;

import com.mojang.brigadier.context.CommandContext;

import dev.ftb.mods.ftblibrary.modern.commands.CommandSourceStack;
import dev.ftb.mods.ftblibrary.modern.core.BlockPos;

/** Modern {@code ColumnPosArgument}: an x and z, relative allowed. */
public final class ColumnPosArgument {

    private ColumnPosArgument() {}

    public static BlockPosArgument columnPos() {
        return BlockPosArgument.columnPos();
    }

    /** The column as modern {@code ColumnPos}: {@code x()} and {@code z()}. */
    public record ColumnPos(int x, int z) {}

    public static ColumnPos getColumnPos(CommandContext<CommandSourceStack> context, String name) {
        BlockPos pos = BlockPosArgument.getBlockPos(context, name);
        return new ColumnPos(pos.getX(), pos.getZ());
    }
}
