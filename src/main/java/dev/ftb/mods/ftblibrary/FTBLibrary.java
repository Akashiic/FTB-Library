package dev.ftb.mods.ftblibrary;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import dev.ftb.mods.ftblibrary.client.FTBLibraryClient;
import dev.ftb.mods.ftblibrary.config.FTBLibraryClientConfig;
import dev.ftb.mods.ftblibrary.config.FTBLibraryServerConfig;
import dev.ftb.mods.ftblibrary.config.FTBLibraryStartupConfig;
import dev.ftb.mods.ftblibrary.config.manager.ConfigManager;
import dev.ftb.mods.ftblibrary.modern.commands.BrigadierCommands;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;
import dev.ftb.mods.ftblibrary.net.FTBLibraryNet;
import dev.ftb.mods.ftblibrary.platform.forge.ServerTasks;
import dev.ftb.mods.ftblibrary.util.ModUtils;
import dev.ftb.mods.ftblibrary.util.PermissionLevelTracker;
import dev.ftb.mods.ftblibrary.util.text.ExtendableTextColor;
import dev.ftb.mods.ftblibrary.util.text.RainbowTextColor;

/** FTB Library for Forge 1.7.10: the upstream mod constructor and lifecycle hooks, on FML's events. */
@Mod(
    modid = FTBLibrary.MOD_ID,
    name = FTBLibrary.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib@[0.12.11,)")
public class FTBLibrary {

    public static final String MOD_ID = "ftblibrary";
    public static final String MOD_NAME = "FTB Library";
    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ConfigManager cfgMgr = ConfigManager.getInstance();
        cfgMgr.init();
        cfgMgr.registerClientConfig(FTBLibraryClientConfig.CONFIG, MOD_ID + ".client_settings");
        if (ModUtils.isDevMode()) {
            cfgMgr.registerStartupConfig(FTBLibraryStartupConfig.CONFIG, MOD_ID + ".startup_settings");
            cfgMgr.registerServerConfig(
                FTBLibraryServerConfig.CONFIG,
                MOD_ID + ".server_settings",
                true,
                FTBLibraryServerConfig::onChanged);
        }

        FTBLibraryNet.register();
        ExtendableTextColor.addCustomColor("ftb:rainbow", RainbowTextColor.INSTANCE);

        var fmlBus = FMLCommonHandler.instance()
            .bus();
        fmlBus.register(ServerTasks.INSTANCE);
        fmlBus.register(PermissionLevelTracker.INSTANCE);
        fmlBus.register(this);

        BrigadierCommands.register(FTBLibraryCommands::registerCommands);

        if (event.getSide()
            .isClient()) {
            FTBLibraryClient.INSTANCE.preInit();
        }
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) {
            FTBLibraryClient.INSTANCE.loadComplete();
        }
    }

    @Mod.EventHandler
    public void serverAboutToStart(FMLServerAboutToStartEvent event) {
        ConfigManager.getInstance()
            .onServerStarting(event.getServer());
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        BrigadierCommands.onServerStarting(event);
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        Level.clearCache();
    }

    @SubscribeEvent
    public void playerJoined(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player) {
            ConfigManager.getInstance()
                .onPlayerLogin(player);
        }
    }
}
