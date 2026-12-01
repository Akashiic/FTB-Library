package dev.ftb.mods.ftblibrary.modern.commands;

import java.util.function.Predicate;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

/** Modern {@code Commands} builders (MC 26.1) for {@link CommandSourceStack}. */
public final class Commands {

    private Commands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    /** As modern {@code Commands.hasPermission(level)}. */
    public static Predicate<CommandSourceStack> hasPermission(int level) {
        return source -> source.hasPermission(level);
    }
}
