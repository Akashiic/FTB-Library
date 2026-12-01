package dev.ftb.mods.ftblibrary;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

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

    /** Modern-Java smoke check: a record and List.of must survive JVM Downgrader on Java 8. */
    private record StartupNote(String phase, List<String> parts) {}

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        StartupNote note = new StartupNote("preInit", List.of(MOD_NAME, Tags.VERSION));
        LOGGER.info("{} {}", note.phase(), String.join(" ", note.parts()));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {}

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
