package dev.ftb.mods.ftblibrary.sidebar;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.api.event.client.SidebarButtonCreatedEvent;
import dev.ftb.mods.ftblibrary.config.FTBLibraryClientConfig;
import dev.ftb.mods.ftblibrary.config.value.StringSidebarMapValue.SideButtonInfo;
import dev.ftb.mods.ftblibrary.platform.event.NativeEventPosting;

/**
 * Sidebar buttons, defined by {@code assets/<namespace>/sidebar_buttons/<name>.json} as upstream. 1.7.10's resource
 * manager cannot list files, so the button ids are found once by looking into every mod's jar or folder (and any
 * mod may {@link #register} more); the JSON itself is read through the resource manager on every reload, so resource
 * packs can still change it. In this port the buttons are drawn as a vertical column next to the inventory (see
 * {@link SidebarInventoryButtons}), in grid order (row, then column).
 */
public class SidebarButtonManager implements IResourceManagerReloadListener {

    public static final SidebarButtonManager INSTANCE = new SidebarButtonManager();
    private static final Pattern BUTTON_FILE = Pattern
        .compile("^assets/([a-z0-9_.-]+)/sidebar_buttons/([a-z0-9_./-]+)\\.json$");

    private final Set<ResourceLocation> knownIds = new LinkedHashSet<>();
    private boolean scanned;
    private final Map<ResourceLocation, RegisteredSidebarButton> buttons = new HashMap<>();
    private final List<SidebarGuiButton> buttonList = new ArrayList<>();

    private SidebarButtonManager() {}

    /** Adds a button file id ({@code namespace:name} for {@code assets/namespace/sidebar_buttons/name.json}). */
    public void register(ResourceLocation id) {
        knownIds.add(id);
    }

    private void scanModSources() {
        if (scanned) {
            return;
        }
        scanned = true;
        Set<File> sources = new LinkedHashSet<>();
        for (ModContainer mod : Loader.instance()
            .getModList()) {
            if (mod.getSource() != null) {
                sources.add(mod.getSource());
            }
        }
        // In a development run the resources sit in folders next to the classes.
        for (java.net.URL url : net.minecraft.launchwrapper.Launch.classLoader.getSources()) {
            if ("file".equals(url.getProtocol())) {
                File f = new File(url.getPath());
                if (f.isDirectory()) {
                    sources.add(f);
                }
            }
        }
        for (File source : sources) {
            try {
                if (source.isDirectory()) {
                    scanDirectory(source.toPath());
                } else if (source.isFile()) {
                    try (ZipFile zip = new ZipFile(source)) {
                        Enumeration<? extends ZipEntry> entries = zip.entries();
                        while (entries.hasMoreElements()) {
                            accept(
                                entries.nextElement()
                                    .getName());
                        }
                    }
                }
            } catch (IOException e) {
                FTBLibrary.LOGGER.debug("Can't scan {} for sidebar buttons: {}", source, e.toString());
            }
        }
    }

    private void scanDirectory(Path root) throws IOException {
        Path assets = root.resolve("assets");
        if (!Files.isDirectory(assets)) {
            return;
        }
        try (Stream<Path> files = Files.walk(assets, 4)) {
            files.forEach(
                p -> accept(
                    root.relativize(p)
                        .toString()
                        .replace(File.separatorChar, '/')));
        }
    }

    private void accept(String path) {
        Matcher m = BUTTON_FILE.matcher(path);
        if (m.matches()) {
            knownIds.add(new ResourceLocation(m.group(1), m.group(2)));
        }
    }

    @Override
    public void onResourceManagerReload(IResourceManager resourceManager) {
        scanModSources();
        buttons.clear();

        for (ResourceLocation id : knownIds) {
            ResourceLocation file = new ResourceLocation(
                id.getResourceDomain(),
                "sidebar_buttons/" + id.getResourcePath() + ".json");
            try (InputStreamReader reader = new InputStreamReader(
                resourceManager.getResource(file)
                    .getInputStream(),
                StandardCharsets.UTF_8)) {
                JsonElement json = new JsonParser().parse(reader);
                SidebarButtonData.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(err -> FTBLibrary.LOGGER.error("Failed to parse sidebar button {}: {}", id, err))
                    .ifPresent(data -> buttons.put(id, new RegisteredSidebarButton(id, data)));
            } catch (IOException | RuntimeException e) {
                FTBLibrary.LOGGER.error("Failed to read sidebar button {}: {}", id, e.toString());
            }
        }

        buttonList.clear();
        List<RegisteredSidebarButton> sortedButtons = buttons.values()
            .stream()
            .sorted(
                Comparator.comparingInt(
                    value -> value.getData()
                        .sortIndex()))
            .collect(Collectors.toList());

        int y = 0;
        int x = 0;

        var buttonConfig = FTBLibraryClientConfig.SIDEBAR_BUTTONS.get();
        var prevConfig = Map.copyOf(buttonConfig);

        for (RegisteredSidebarButton buttonEntry : sortedButtons) {
            SideButtonInfo buttonSettings = buttonConfig.get(
                buttonEntry.getId()
                    .toString());
            if (buttonSettings == null) {
                buttonSettings = new SideButtonInfo(
                    buttonEntry.getData()
                        .defaultEnabled(),
                    x,
                    y);
                buttonConfig.put(
                    buttonEntry.getId()
                        .toString(),
                    buttonSettings);
            }
            buttonList.add(
                new SidebarGuiButton(
                    new GridLocation(buttonSettings.xPos(), buttonSettings.yPos()),
                    buttonSettings.enabled(),
                    buttonEntry));

            if (++x >= 4) {
                x = 0;
                y++;
            }
        }

        for (RegisteredSidebarButton value : buttons.values()) {
            NativeEventPosting.get()
                .postEvent(new SidebarButtonCreatedEvent.Data(value));
        }

        if (!prevConfig.equals(buttonConfig)) {
            FTBLibraryClientConfig.save();
        }
    }

    public List<SidebarGuiButton> getButtonList() {
        return buttonList;
    }

    /** Enabled buttons in grid order (row, then column), visible ones only unless {@code all}. */
    public List<SidebarGuiButton> getEnabledButtonList(boolean all) {
        return buttonList.stream()
            .filter(SidebarGuiButton::isEnabled)
            .filter(
                button -> all || button.getSidebarButton()
                    .canSee())
            .sorted(
                Comparator.comparingInt(
                    (SidebarGuiButton b) -> b.getGridLocation()
                        .y())
                    .thenComparingInt(
                        b -> b.getGridLocation()
                            .x()))
            .collect(Collectors.toList());
    }

    public List<SidebarGuiButton> getDisabledButtonList(boolean all) {
        return buttonList.stream()
            .filter(button -> !button.isEnabled())
            .filter(
                button -> all || button.getSidebarButton()
                    .canSee())
            .collect(Collectors.toList());
    }

    public Collection<RegisteredSidebarButton> getButtons() {
        return buttons.values();
    }

    public Optional<RegisteredSidebarButton> getButton(ResourceLocation id) {
        return Optional.ofNullable(buttons.get(id));
    }
}
