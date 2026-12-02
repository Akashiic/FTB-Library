package dev.ftb.mods.ftblibrary.modern.resources;

import java.util.Locale;

import net.minecraft.util.ResourceLocation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;

/**
 * The static side of modern {@code Identifier} (MC 26.1) for 1.7.10's {@link ResourceLocation}: parsing, validation
 * and codecs. 1.7.10 lower-cases only the namespace and accepts any path; these keep the modern rules.
 */
public final class Identifiers {

    public static final String DEFAULT_NAMESPACE = "minecraft";
    public static final Codec<ResourceLocation> CODEC = Codec.STRING
        .comapFlatMap(Identifiers::read, ResourceLocation::toString);
    public static final StreamCodec<ByteBuf, ResourceLocation> STREAM_CODEC = ByteBufCodecs.STRING_UTF8
        .map(ResourceLocation::new, ResourceLocation::toString);

    private Identifiers() {}

    public static ResourceLocation fromNamespaceAndPath(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation withDefaultNamespace(String path) {
        return new ResourceLocation(DEFAULT_NAMESPACE, path);
    }

    /** Throws on an invalid id, as modern {@code Identifier.parse} does. */
    public static ResourceLocation parse(String id) {
        return read(id).getOrThrow(IllegalArgumentException::new);
    }

    /** {@code null} on an invalid id. */
    public static ResourceLocation tryParse(String id) {
        return id == null ? null
            : read(id).result()
                .orElse(null);
    }

    public static ResourceLocation tryBuild(String namespace, String path) {
        return isValidNamespace(namespace) && isValidPath(path) ? new ResourceLocation(namespace, path) : null;
    }

    /** Reads an id from a command, as modern {@code Identifier.read(StringReader)}. */
    public static ResourceLocation read(com.mojang.brigadier.StringReader reader)
        throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && isAllowedInIdentifier(reader.peek())) {
            reader.skip();
        }
        String id = reader.getString()
            .substring(start, reader.getCursor());
        DataResult<ResourceLocation> result = read(id);
        if (result.result()
            .isPresent()) {
            return result.result()
                .get();
        }
        reader.setCursor(start);
        throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(
            dev.ftb.mods.ftblibrary.modern.network.chat.Component.translatable("argument.id.invalid"))
                .createWithContext(reader);
    }

    public static boolean isAllowedInIdentifier(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c == '_' || c == ':' || c == '/' || c == '.' || c == '-';
    }

    public static DataResult<ResourceLocation> read(String id) {
        int colon = id.indexOf(':');
        String namespace = colon >= 0 ? id.substring(0, colon) : DEFAULT_NAMESPACE;
        String path = colon >= 0 ? id.substring(colon + 1) : id;
        if (namespace.isEmpty()) {
            namespace = DEFAULT_NAMESPACE;
        }
        if (!isValidNamespace(namespace)) {
            String ns = namespace;
            return DataResult.error(() -> "Non [a-z0-9_.-] character in namespace of location: " + ns + ":" + path);
        }
        if (!isValidPath(path)) {
            String ns = namespace;
            return DataResult.error(() -> "Non [a-z0-9/._-] character in path of location: " + ns + ":" + path);
        }
        return DataResult.success(new ResourceLocation(namespace, path));
    }

    public static boolean isValidNamespace(String namespace) {
        for (int i = 0; i < namespace.length(); i++) {
            char c = namespace.charAt(i);
            if (!(c == '_' || c == '-' || c == '.' || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPath(String path) {
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            if (!(c == '_' || c == '-' || c == '.' || c == '/' || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'))) {
                return false;
            }
        }
        return true;
    }

    /** Modern {@code Identifier#toLanguageKey(prefix)}: {@code prefix.namespace.path}. */
    public static String toLanguageKey(ResourceLocation id, String prefix) {
        return prefix + "."
            + id.getResourceDomain()
            + "."
            + id.getResourcePath()
                .replace('/', '.');
    }

    /** Modern {@code Identifier#toLanguageKey()}: {@code namespace.path}. */
    public static String toLanguageKey(ResourceLocation id) {
        return id.getResourceDomain() + "."
            + id.getResourcePath()
                .replace('/', '.');
    }

    /** Lower case with every other character turned into '_', for names that become paths. */
    public static String sanitizePath(String name) {
        StringBuilder sb = new StringBuilder();
        for (char c : name.toLowerCase(Locale.ROOT)
            .toCharArray()) {
            sb.append((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-' || c == '/' ? c : '_');
        }
        return sb.toString();
    }
}
