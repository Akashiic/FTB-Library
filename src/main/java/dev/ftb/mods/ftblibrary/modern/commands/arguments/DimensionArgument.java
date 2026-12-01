package dev.ftb.mods.ftblibrary.modern.commands.arguments;

import java.util.concurrent.CompletableFuture;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import dev.ftb.mods.ftblibrary.modern.commands.CommandSourceStack;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;

/**
 * A dimension by its modern-style id ({@code minecraft:the_nether}, {@code twilightforest:twilight_forest}, see
 * {@link Level}) or by its 1.7.10 number, as modern {@code DimensionArgument}.
 */
public final class DimensionArgument implements ArgumentType<ResourceLocation> {

    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
        id -> Component.translatable("argument.dimension.invalid", id));

    private DimensionArgument() {}

    public static DimensionArgument dimension() {
        return new DimensionArgument();
    }

    @Override
    public ResourceLocation parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        String token = reader.getString()
            .substring(start, reader.getCursor());
        try {
            return Level.key(Integer.parseInt(token))
                .identifier();
        } catch (NumberFormatException ignored) {
            return Identifiers.parse(token);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String remaining = builder.getRemainingLowerCase();
        for (Integer id : DimensionManager.getIDs()) {
            String key = Level.key(id)
                .identifier()
                .toString();
            if (key.startsWith(remaining) || key.substring(key.indexOf(':') + 1)
                .startsWith(remaining)) {
                builder.suggest(key);
            }
        }
        return builder.buildFuture();
    }

    public static WorldServer getDimension(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        ResourceLocation id = context.getArgument(name, ResourceLocation.class);
        WorldServer world = Level.get(
            context.getSource()
                .getServer(),
            dev.ftb.mods.ftblibrary.modern.resources.ResourceKey
                .create(dev.ftb.mods.ftblibrary.modern.core.registries.Registries.DIMENSION, id));
        if (world == null) {
            throw ERROR_INVALID_VALUE.create(id);
        }
        return world;
    }
}
