package dev.ftb.mods.ftblibrary.config;

import static dev.ftb.mods.ftblibrary.FTBLibrary.MOD_ID;

import java.util.HashMap;
import java.util.List;

import dev.ftb.mods.ftblibrary.config.manager.ConfigManager;
import dev.ftb.mods.ftblibrary.config.value.BooleanValue;
import dev.ftb.mods.ftblibrary.config.value.Config;
import dev.ftb.mods.ftblibrary.config.value.EnumValue;
import dev.ftb.mods.ftblibrary.config.value.IntArrayValue;
import dev.ftb.mods.ftblibrary.config.value.StringListValue;
import dev.ftb.mods.ftblibrary.config.value.StringSidebarMapValue;
import dev.ftb.mods.ftblibrary.util.NameMap;

public interface FTBLibraryClientConfig {

    String KEY = MOD_ID + "-client";

    Config CONFIG = Config.create(KEY)
        .standardTopLevelComment("FTB Library", KEY, true);

    Config TOOLTIPS = CONFIG.addGroup("tooltips");

    BooleanValue ITEM_MODNAME = TOOLTIPS.addBoolean("item_modname", false)
        .comment(
            "Add the name of the mod that items belong to in the item selection GUI.\n"
                + "Note that several common mods also do this (modnametooltip,WTHIT,EMI...) so this is false by default");
    BooleanValue FLUID_MODNAME = TOOLTIPS.addBoolean("fluid_modname", true)
        .comment("Add the name of the mod that fluids belong to in the fluid selection GUI.");
    BooleanValue IMAGE_MODNAME = TOOLTIPS.addBoolean("image_modname", true)
        .comment("Add the name of the mod that images belong to in the image selection GUI.");
    BooleanValue ENTITY_MODNAME = TOOLTIPS.addBoolean("entity_modname", true)
        .comment("Add the name of the mod that entities belong to in the entity face selection GUI.");

    Config COLOR = CONFIG.addGroup("colorselector");
    IntArrayValue RECENT = COLOR.addIntArray("recents", new int[0])
        .comment("Colors recently selected in the color selector")
        .excludedFromGui();

    Config SIDEBAR = CONFIG.addGroup("sidebar");
    BooleanValue SIDEBAR_ENABLED = SIDEBAR.addBoolean("enabled", true)
        .comment("Enable the sidebar");
    EnumValue<SidebarPosition> SIDEBAR_POSITION = SIDEBAR
        .addEnum("position", SidebarPosition.NAME_MAP, SidebarPosition.TOP_LEFT)
        .comment("Position of the sidebar");

    // Port addition (TEOF modpack): these buttons go in the column next to the inventory, under AkashInvButtons'
    // own; the others keep upstream's place, a group in a corner of the screen (see SidebarInventoryButtons).
    StringListValue SIDEBAR_INVENTORY_COLUMN = SIDEBAR
        .addStringList("inventory_column", List.of("ftbchunks:chunks", "ftbchunks:claim_chunks"))
        .comment("Sidebar buttons drawn in a column at the left of the inventory instead of the corner group");

    StringSidebarMapValue SIDEBAR_BUTTONS = SIDEBAR.add(new StringSidebarMapValue(SIDEBAR, "buttons", new HashMap<>()));

    /**
     * Just for convenience.
     */
    static void save() {
        ConfigManager.getInstance()
            .save(KEY);
    }

    enum SidebarPosition {

        TOP_LEFT(false, false),
        TOP_RIGHT(false, true),
        BOTTOM_LEFT(true, false),
        BOTTOM_RIGHT(true, true);

        public static final NameMap<SidebarPosition> NAME_MAP = NameMap.of(TOP_LEFT, SidebarPosition.values())
            .baseNameKey("ftblibrary.panel.position")
            .create();
        private final boolean isBottom;
        private final boolean isRight;

        SidebarPosition(boolean isBottom, boolean isRight) {
            this.isBottom = isBottom;
            this.isRight = isRight;
        }

        public boolean isBottom() {
            return isBottom;
        }

        public boolean isRight() {
            return isRight;
        }
    }
}
