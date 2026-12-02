package dev.ftb.mods.ftblibrary.platform.forge;

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import net.minecraft.launchwrapper.Launch;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.relauncher.Side;
import dev.ftb.mods.ftblibrary.platform.Env;
import dev.ftb.mods.ftblibrary.platform.Misc;
import dev.ftb.mods.ftblibrary.platform.Mod;
import dev.ftb.mods.ftblibrary.platform.Paths;
import dev.ftb.mods.ftblibrary.platform.Platform;
import dev.ftb.mods.ftblibrary.platform.network.Networking;

/** The Forge 1.7.10 implementation of upstream's {@link Platform}. */
public final class ForgePlatform implements Platform {

    public static final ForgePlatform INSTANCE = new ForgePlatform();

    private final ForgeMisc misc = new ForgeMisc();
    private final ForgeNetworking networking = new ForgeNetworking();
    private final Paths paths = new Paths() {

        @Override
        public Path gamePath() {
            return Loader.instance()
                .getConfigDir()
                .getAbsoluteFile()
                .getParentFile()
                .toPath();
        }

        @Override
        public Path configPath() {
            return Loader.instance()
                .getConfigDir()
                .toPath();
        }

        @Override
        public Path modsPath() {
            return gamePath().resolve("mods");
        }
    };

    private ForgePlatform() {}

    @Override
    public Env env() {
        return FMLCommonHandler.instance()
            .getSide() == Side.CLIENT ? Env.CLIENT : Env.SERVER;
    }

    @Override
    public boolean isDev() {
        Object deobf = Launch.blackboard == null ? null : Launch.blackboard.get("fml.deobfuscatedEnvironment");
        return Boolean.TRUE.equals(deobf);
    }

    @Override
    public Optional<Mod> getMod(String modId) {
        ModContainer container = Loader.instance()
            .getIndexedModList()
            .get(modId);
        return Optional.ofNullable(container)
            .map(ForgePlatform::wrap);
    }

    @Override
    public boolean isModLoaded(String modId) {
        return Loader.isModLoaded(modId);
    }

    @Override
    public Collection<Mod> getMods() {
        List<ModContainer> mods = Loader.instance()
            .getModList();
        return mods.stream()
            .map(ForgePlatform::wrap)
            .collect(Collectors.toList());
    }

    @Override
    public Misc misc() {
        return misc;
    }

    @Override
    public Paths paths() {
        return paths;
    }

    @Override
    public Networking networking() {
        return networking;
    }

    private static Mod wrap(ModContainer container) {
        return new Mod() {

            @Override
            public String modId() {
                return container.getModId();
            }

            @Override
            public String version() {
                return container.getVersion();
            }

            @Override
            public String name() {
                return container.getName();
            }

            @Override
            public String description() {
                return container.getMetadata() != null && container.getMetadata().description != null
                    ? container.getMetadata().description
                    : "";
            }
        };
    }
}
