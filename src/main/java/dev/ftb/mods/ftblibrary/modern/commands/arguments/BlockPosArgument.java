package dev.ftb.mods.ftblibrary.modern.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import dev.ftb.mods.ftblibrary.modern.commands.CommandSourceStack;
import dev.ftb.mods.ftblibrary.modern.core.BlockPos;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.world.phys.Vec3;

/** Three block coordinates, each absolute or relative ({@code ~}, {@code ~2}), as modern {@code BlockPosArgument}. */
public final class BlockPosArgument implements ArgumentType<BlockPosArgument.Coordinates> {

    public static final SimpleCommandExceptionType ERROR_NOT_LOADED = new SimpleCommandExceptionType(
        Component.translatable("argument.pos.unloaded"));
    public static final SimpleCommandExceptionType ERROR_INCOMPLETE = new SimpleCommandExceptionType(
        Component.translatable("argument.pos3d.incomplete"));

    private final int count;

    private BlockPosArgument(int count) {
        this.count = count;
    }

    public static BlockPosArgument blockPos() {
        return new BlockPosArgument(3);
    }

    /** Two coordinates (x and z), as modern {@code ColumnPosArgument}. */
    public static BlockPosArgument columnPos() {
        return new BlockPosArgument(2);
    }

    public record Coordinates(int[] values, boolean[] relative) {

        public BlockPos resolve(CommandSourceStack source) {
            Vec3 p = source.getPosition();
            double[] base = values.length == 3 ? new double[] { p.x(), p.y(), p.z() } : new double[] { p.x(), p.z() };
            int[] out = new int[values.length];
            for (int i = 0; i < values.length; i++) {
                out[i] = relative[i] ? (int) Math.floor(base[i]) + values[i] : values[i];
            }
            return values.length == 3 ? new BlockPos(out[0], out[1], out[2]) : new BlockPos(out[0], 0, out[1]);
        }
    }

    @Override
    public Coordinates parse(StringReader reader) throws CommandSyntaxException {
        int[] values = new int[count];
        boolean[] relative = new boolean[count];
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                if (!reader.canRead() || reader.peek() != ' ') {
                    throw ERROR_INCOMPLETE.createWithContext(reader);
                }
                reader.skip();
            }
            if (reader.canRead() && reader.peek() == '~') {
                reader.skip();
                relative[i] = true;
                values[i] = reader.canRead() && reader.peek() != ' ' ? reader.readInt() : 0;
            } else {
                values[i] = reader.readInt();
            }
        }
        return new Coordinates(values, relative);
    }

    public static BlockPos getBlockPos(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Coordinates.class)
            .resolve(context.getSource());
    }

    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        BlockPos pos = getBlockPos(context, name);
        if (!context.getSource()
            .getLevel()
            .blockExists(pos.getX(), pos.getY(), pos.getZ())) {
            throw ERROR_NOT_LOADED.create();
        }
        return pos;
    }

    public static BlockPos getSpawnablePos(CommandContext<CommandSourceStack> context, String name) {
        return getBlockPos(context, name);
    }
}
