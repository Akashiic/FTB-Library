package dev.ftb.mods.ftblibrary.modern.world.level;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import dev.ftb.mods.ftblibrary.modern.core.registries.Registries;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.modern.resources.ResourceKey;

/**
 * Dimension keys for 1.7.10. Modern code names a dimension with a {@code ResourceKey<Level>}; 1.7.10 numbers them.
 * The vanilla three keep their modern ids; a mod's dimension is {@code <mod id>:<its name>} (the mod that owns the
 * provider's package, and {@link WorldProvider#getDimensionName()} as a path), e.g.
 * {@code twilightforest:twilight_forest}, the same on client and server. Should two dimensions get the same id, the
 * higher number gets {@code _<number>} appended (the table is built in number order, so this is stable).
 * <p>
 * This class is only a namespace and a type tag: there is no modern {@code Level} object.
 */
public final class Level {

    public static final ResourceKey<Level> OVERWORLD = vanilla("overworld");
    public static final ResourceKey<Level> NETHER = vanilla("the_nether");
    public static final ResourceKey<Level> END = vanilla("the_end");

    private static final Map<Integer, ResourceKey<Level>> BY_ID = new HashMap<>();
    private static final Map<ResourceKey<Level>, Integer> BY_KEY = new HashMap<>();
    private static boolean tableBuilt;

    private Level() {}

    private static ResourceKey<Level> vanilla(String path) {
        return ResourceKey.create(Registries.DIMENSION, new ResourceLocation("minecraft", path));
    }

    public static ResourceKey<Level> dimension(World world) {
        return key(world.provider.dimensionId);
    }

    public static synchronized ResourceKey<Level> key(int id) {
        switch (id) {
            case 0:
                return OVERWORLD;
            case -1:
                return NETHER;
            case 1:
                return END;
            default:
                break;
        }
        buildTable();
        ResourceKey<Level> key = BY_ID.get(id);
        if (key == null) {
            // A dimension registered after the table was built (Mystcraft ages, Galacticraft stations...).
            key = add(id);
        }
        return key;
    }

    /** The dimension number, or {@code null} if no registered dimension has this key. */
    public static synchronized Integer id(ResourceKey<Level> key) {
        if (key == OVERWORLD) {
            return 0;
        }
        if (key == NETHER) {
            return -1;
        }
        if (key == END) {
            return 1;
        }
        buildTable();
        Integer id = BY_KEY.get(key);
        if (id == null) {
            for (Integer registered : DimensionManager.getIDs()) {
                if (!BY_ID.containsKey(registered)) {
                    add(registered);
                }
            }
            id = BY_KEY.get(key);
        }
        return id;
    }

    /** The loaded server world for this key, or {@code null}. */
    public static WorldServer get(MinecraftServer server, ResourceKey<Level> key) {
        Integer id = id(key);
        return id == null ? null : DimensionManager.getWorld(id);
    }

    /** Forgets the table; called when a server stops or the client leaves, as dimensions can change. */
    public static synchronized void clearCache() {
        BY_ID.clear();
        BY_KEY.clear();
        tableBuilt = false;
    }

    private static void buildTable() {
        if (tableBuilt) {
            return;
        }
        tableBuilt = true;
        Integer[] ids = DimensionManager.getStaticDimensionIDs();
        Arrays.sort(ids);
        for (Integer id : ids) {
            if (id != 0 && id != -1 && id != 1 && !BY_ID.containsKey(id)) {
                add(id);
            }
        }
    }

    private static ResourceKey<Level> add(int id) {
        ResourceLocation location = computeId(id);
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, location);
        if (BY_KEY.containsKey(key)) {
            key = ResourceKey.create(
                Registries.DIMENSION,
                new ResourceLocation(location.getResourceDomain(), location.getResourcePath() + "_" + id));
        }
        BY_ID.put(id, key);
        BY_KEY.put(key, id);
        return key;
    }

    private static ResourceLocation computeId(int id) {
        WorldProvider provider = null;
        WorldServer loaded = DimensionManager.getWorld(id);
        if (loaded != null) {
            provider = loaded.provider;
        } else if (DimensionManager.isDimensionRegistered(id)) {
            try {
                provider = DimensionManager.createProviderFor(id);
            } catch (Throwable ignored) {
                // Some providers need a world to be built; they get the numeric id.
            }
        }
        if (provider == null) {
            return new ResourceLocation("minecraft", "dim_" + id);
        }
        String name;
        try {
            name = provider.getDimensionName();
        } catch (Throwable ignored) {
            name = null;
        }
        String path = name == null || name.isEmpty() ? "dim_" + id : Identifiers.sanitizePath(name);
        return new ResourceLocation(ownerNamespace(provider.getClass()), path);
    }

    private static String ownerNamespace(Class<?> providerClass) {
        Package pkg = providerClass.getPackage();
        String packageName = pkg != null ? pkg.getName() : "";
        if (!packageName.startsWith("net.minecraft.")) {
            for (ModContainer mod : Loader.instance()
                .getModList()) {
                if (mod.getOwnedPackages()
                    .contains(packageName)) {
                    return Identifiers.sanitizePath(mod.getModId());
                }
            }
        }
        return "minecraft";
    }
}
