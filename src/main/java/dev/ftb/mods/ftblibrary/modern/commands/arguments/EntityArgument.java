package dev.ftb.mods.ftblibrary.modern.commands.arguments;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import dev.ftb.mods.ftblibrary.modern.commands.CommandSourceStack;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.server.ServerCompat;

/**
 * Players (and entities) by name or 1.7.10 selector ({@code @p}, {@code @a}, {@code @r}, with 1.7.10's
 * {@code [r=..]} arguments), as modern {@code EntityArgument}. Entities other than players are found only by selector.
 */
public final class EntityArgument implements ArgumentType<String> {

    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_ENTITY = new SimpleCommandExceptionType(
        Component.translatable("argument.entity.toomany"));
    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_PLAYER = new SimpleCommandExceptionType(
        Component.translatable("argument.player.toomany"));
    public static final SimpleCommandExceptionType NO_ENTITIES_FOUND = new SimpleCommandExceptionType(
        Component.translatable("argument.entity.notfound.entity"));
    public static final SimpleCommandExceptionType NO_PLAYERS_FOUND = new SimpleCommandExceptionType(
        Component.translatable("commands.generic.player.notFound"));
    /** Upstream name for "player not found". */
    public static final SimpleCommandExceptionType ERROR = NO_PLAYERS_FOUND;

    private final boolean single;
    private final boolean playersOnly;

    private EntityArgument(boolean single, boolean playersOnly) {
        this.single = single;
        this.playersOnly = playersOnly;
    }

    public static EntityArgument entity() {
        return new EntityArgument(true, false);
    }

    public static EntityArgument entities() {
        return new EntityArgument(false, false);
    }

    public static EntityArgument player() {
        return new EntityArgument(true, true);
    }

    public static EntityArgument players() {
        return new EntityArgument(false, true);
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        if (reader.canRead() && reader.peek() == '@') {
            // A selector runs to the end of its brackets, or to the next space.
            while (reader.canRead() && reader.peek() != ' ') {
                if (reader.peek() == '[') {
                    while (reader.canRead() && reader.peek() != ']') {
                        reader.skip();
                    }
                }
                if (reader.canRead()) {
                    reader.skip();
                }
            }
            return reader.getString()
                .substring(start, reader.getCursor());
        }
        return reader.readUnquotedString();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String remaining = builder.getRemainingLowerCase();
        for (EntityPlayerMP p : ServerCompat.players()) {
            String name = ServerCompat.name(p);
            if (name.toLowerCase(java.util.Locale.ROOT)
                .startsWith(remaining)) {
                builder.suggest(name);
            }
        }
        if ("@".startsWith(remaining) || remaining.startsWith("@")) {
            for (String s : new String[] { "@p", "@a", "@r" }) {
                if (s.startsWith(remaining)) {
                    builder.suggest(s);
                }
            }
        }
        return builder.buildFuture();
    }

    @SuppressWarnings("unchecked")
    private static List<Entity> resolve(CommandSourceStack source, String token, boolean playersOnly) {
        List<Entity> found = new ArrayList<>();
        if (token.startsWith("@")) {
            EntityPlayerMP[] matches = PlayerSelector.matchPlayers(source.sender(), token);
            if (matches != null) {
                java.util.Collections.addAll(found, matches);
            }
        } else {
            EntityPlayerMP p = ServerCompat.player(source.getServer(), token);
            if (p != null) {
                found.add(p);
            }
        }
        return found;
    }

    public static EntityPlayerMP getPlayer(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        List<Entity> found = resolve(context.getSource(), context.getArgument(name, String.class), true);
        if (found.isEmpty()) {
            throw NO_PLAYERS_FOUND.create();
        }
        if (found.size() > 1) {
            throw ERROR_NOT_SINGLE_PLAYER.create();
        }
        return (EntityPlayerMP) found.get(0);
    }

    public static Collection<EntityPlayerMP> getPlayers(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        List<EntityPlayerMP> players = new ArrayList<>();
        for (Entity e : resolve(context.getSource(), context.getArgument(name, String.class), true)) {
            if (e instanceof EntityPlayerMP p) {
                players.add(p);
            }
        }
        if (players.isEmpty()) {
            throw NO_PLAYERS_FOUND.create();
        }
        return players;
    }

    public static Entity getEntity(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        List<Entity> found = resolve(context.getSource(), context.getArgument(name, String.class), false);
        if (found.isEmpty()) {
            throw NO_ENTITIES_FOUND.create();
        }
        if (found.size() > 1) {
            throw ERROR_NOT_SINGLE_ENTITY.create();
        }
        return found.get(0);
    }

    public static Collection<? extends Entity> getEntities(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        List<Entity> found = resolve(context.getSource(), context.getArgument(name, String.class), false);
        if (found.isEmpty()) {
            throw NO_ENTITIES_FOUND.create();
        }
        return found;
    }
}
