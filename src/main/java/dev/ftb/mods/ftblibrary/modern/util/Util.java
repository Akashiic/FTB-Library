package dev.ftb.mods.ftblibrary.modern.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

/** The parts of modern {@code net.minecraft.Util} (MC 26.1) the FTB mods use. */
public final class Util {

    public static final UUID NIL_UUID = new UUID(0L, 0L);

    private Util() {}

    public static <T> T make(T object, Consumer<? super T> initializer) {
        initializer.accept(object);
        return object;
    }

    public static <T> T make(Supplier<T> factory) {
        return factory.get();
    }

    public static long getMillis() {
        return System.nanoTime() / 1_000_000L;
    }

    public static long getNanos() {
        return System.nanoTime();
    }

    public static long getEpochMillis() {
        return System.currentTimeMillis();
    }

    public static <T, R> Function<T, R> memoize(Function<T, R> function) {
        Map<T, R> cache = new ConcurrentHashMap<>();
        return key -> cache.computeIfAbsent(key, function);
    }

    public static <T, U, R> BiFunction<T, U, R> memoize(BiFunction<T, U, R> function) {
        Map<java.util.List<Object>, R> cache = new ConcurrentHashMap<>();
        return (a, b) -> cache.computeIfAbsent(java.util.Arrays.asList(a, b), k -> function.apply(a, b));
    }

    public static String makeDescriptionId(String type, ResourceLocation id) {
        return id == null ? type + ".unregistered_sadface"
            : type + "."
                + id.getResourceDomain()
                + "."
                + id.getResourcePath()
                    .replace('/', '.');
    }

    public static int offsetByCodepoints(String input, int pos, int offset) {
        int length = input.length();
        if (offset >= 0) {
            for (int i = 0; pos < length && i < offset; i++) {
                if (Character.isHighSurrogate(input.charAt(pos++)) && pos < length
                    && Character.isLowSurrogate(input.charAt(pos))) {
                    pos++;
                }
            }
        } else {
            for (int i = offset; pos > 0 && i < 0; i++) {
                pos--;
                if (Character.isLowSurrogate(input.charAt(pos)) && pos > 0
                    && Character.isHighSurrogate(input.charAt(pos - 1))) {
                    pos--;
                }
            }
        }
        return pos;
    }

    /** Opens URLs and files with the desktop, as modern {@code Util.getPlatform().openUri()}. */
    public static OS getPlatform() {
        return OS.INSTANCE;
    }

    public enum OS {

        INSTANCE;

        public void openUri(java.net.URI uri) {
            try {
                java.awt.Desktop.getDesktop()
                    .browse(uri);
            } catch (Throwable e) {
                org.apache.logging.log4j.LogManager.getLogger()
                    .error("Couldn't open link: {}", uri, e);
            }
        }

        public void openUri(String uri) {
            openUri(java.net.URI.create(uri));
        }

        public void openFile(java.io.File file) {
            try {
                java.awt.Desktop.getDesktop()
                    .open(file);
            } catch (Throwable e) {
                org.apache.logging.log4j.LogManager.getLogger()
                    .error("Couldn't open file: {}", file, e);
            }
        }

        public void openPath(java.nio.file.Path path) {
            openFile(path.toFile());
        }
    }
}
