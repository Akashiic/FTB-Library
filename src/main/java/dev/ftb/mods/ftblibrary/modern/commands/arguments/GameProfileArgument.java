package dev.ftb.mods.ftblibrary.modern.commands.arguments;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.player.EntityPlayerMP;

import com.mojang.authlib.GameProfile;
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
import dev.ftb.mods.ftblibrary.modern.server.players.NameAndId;

/**
 * Players by name, online or not (the server's profile cache knows those who have played), or by selector, as modern
 * {@code GameProfileArgument}.
 */
public final class GameProfileArgument implements ArgumentType<String> {

    public static final SimpleCommandExceptionType ERROR_UNKNOWN_PLAYER = new SimpleCommandExceptionType(
        Component.translatable("argument.player.unknown"));

    private GameProfileArgument() {}

    public static GameProfileArgument gameProfile() {
        return new GameProfileArgument();
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        return reader.getString()
            .substring(start, reader.getCursor());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String remaining = builder.getRemainingLowerCase();
        for (EntityPlayerMP p : ServerCompat.players()) {
            String name = ServerCompat.name(p);
            if (name.toLowerCase(Locale.ROOT)
                .startsWith(remaining)) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    public static Collection<NameAndId> getGameProfiles(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        String token = context.getArgument(name, String.class);
        CommandSourceStack source = context.getSource();
        List<NameAndId> result = new ArrayList<>();
        if (token.startsWith("@")) {
            EntityPlayerMP[] players = PlayerSelector.matchPlayers(source.sender(), token);
            if (players != null) {
                for (EntityPlayerMP p : players) {
                    result.add(NameAndId.of(p));
                }
            }
        } else {
            EntityPlayerMP online = ServerCompat.player(source.getServer(), token);
            if (online != null) {
                result.add(NameAndId.of(online));
            } else {
                GameProfile cached = source.getServer()
                    .func_152358_ax()
                    .func_152655_a(token);
                if (cached != null) {
                    result.add(new NameAndId(cached));
                }
            }
        }
        if (result.isEmpty()) {
            throw ERROR_UNKNOWN_PLAYER.create();
        }
        return result;
    }
}
