package dev.ftb.mods.ftblibrary.modern.commands.arguments;

import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.commands.CommandSourceStack;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;

/** One of the 16 chat colours by name, as modern {@code ColorArgument}. */
public final class ColorArgument implements ArgumentType<ChatFormatting> {

    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
        color -> Component.translatable("argument.color.invalid", color));

    private ColorArgument() {}

    public static ColorArgument color() {
        return new ColorArgument();
    }

    @Override
    public ChatFormatting parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        ChatFormatting f = ChatFormatting.getByName(name);
        if (f != null && f.isColor()) {
            return f;
        }
        throw ERROR_INVALID_VALUE.createWithContext(reader, name);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for (String name : ChatFormatting.getNames(true, false)) {
            if (name.startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    public static ChatFormatting getColor(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, ChatFormatting.class);
    }
}
