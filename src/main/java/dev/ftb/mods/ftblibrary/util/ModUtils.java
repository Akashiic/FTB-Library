package dev.ftb.mods.ftblibrary.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;
import dev.ftb.mods.ftblibrary.platform.Platform;

public class ModUtils {

    private static final Map<String, String> modId2Name = new HashMap<>();

    public static Optional<String> getModName(String modId) {
        if (modId2Name.isEmpty()) {
            Platform.get()
                .getMods()
                .forEach(mod -> modId2Name.put(mod.modId(), mod.name()));
        }

        return Optional.ofNullable(modId2Name.get(modId));
    }

    public static Optional<String> getModName(Item item) {
        GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(item);
        return id == null ? Optional.empty() : getModName(id.modId);
    }

    public static boolean isDevMode() {
        return Platform.get()
            .isDev()
            || System.getenv()
                .containsKey("FTB_DEVMODE");
    }
}
