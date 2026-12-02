package dev.ftb.mods.ftblibrary.modern.commands;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import net.minecraft.util.ResourceLocation;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

/** The static suggestion helpers of modern {@code SharedSuggestionProvider} (MC 26.1). */
public final class SharedSuggestionProvider {

    private SharedSuggestionProvider() {}

    public static CompletableFuture<Suggestions> suggest(Iterable<String> values, SuggestionsBuilder builder) {
        String remaining = builder.getRemaining()
            .toLowerCase(Locale.ROOT);
        for (String value : values) {
            if (matchesSubStr(remaining, value.toLowerCase(Locale.ROOT))) {
                builder.suggest(value);
            }
        }
        return builder.buildFuture();
    }

    public static CompletableFuture<Suggestions> suggest(Stream<String> values, SuggestionsBuilder builder) {
        return suggest(values::iterator, builder);
    }

    public static CompletableFuture<Suggestions> suggest(String[] values, SuggestionsBuilder builder) {
        return suggest(java.util.Arrays.asList(values), builder);
    }

    public static CompletableFuture<Suggestions> suggestResource(Iterable<ResourceLocation> values,
        SuggestionsBuilder builder) {
        java.util.List<String> ids = new java.util.ArrayList<>();
        values.forEach(id -> ids.add(id.toString()));
        return suggest(ids, builder);
    }

    /** As modern: the input matches at the start of the value or right after a '_', ':', '/' or '.'. */
    public static boolean matchesSubStr(String input, String value) {
        for (int i = 0; !value.startsWith(input, i); i++) {
            int next = indexOfSeparator(value, i);
            if (next < 0) {
                return false;
            }
            i = next;
        }
        return true;
    }

    private static int indexOfSeparator(String value, int from) {
        int best = -1;
        for (char c : new char[] { '_', ':', '/', '.' }) {
            int at = value.indexOf(c, from);
            if (at >= 0 && (best < 0 || at < best)) {
                best = at;
            }
        }
        return best;
    }
}
