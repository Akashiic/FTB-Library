package dev.ftb.mods.ftblibrary.client.util;

import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.api.event.client.AllowChatCommandEvent;
import dev.ftb.mods.ftblibrary.api.event.client.CustomClickEvent;
import dev.ftb.mods.ftblibrary.client.gui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.platform.fluid.FluidStack;
import net.minecraft.IdentifierException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import dev.ftb.mods.ftblibrary.modern.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ResourceLocation;
import net.minecraft.server.permissions.Permissions;
import dev.ftb.mods.ftblibrary.modern.util.Util;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.item.ItemStack;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;

public class ClientUtils {
    public static final BooleanSupplier IS_CLIENT_OP = () ->
            Minecraft.getMinecraft().thePlayer != null && Minecraft.getMinecraft().thePlayer.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);

    public static final List<Runnable> RUN_LATER = new ArrayList<>();

    public static void execClientCommand(String command, boolean printChat) {
        if (!command.isEmpty() && Minecraft.getMinecraft().thePlayer != null) {
            if (AllowChatCommandEvent.TYPE.post(new AllowChatCommandEvent.Data(command))) {
                if (printChat) {
                    Minecraft.getMinecraft().ingameGUI.getChat().addRecentChat(command);
                }
                Minecraft.getMinecraft().thePlayer.connection.sendCommand(command.replaceFirst("/", ""));
            }
        }
    }

    public static void runLater(final Runnable runnable) {
        RUN_LATER.add(runnable);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public static <T> T getGuiAs(GuiScreen gui, Class<T> clazz) {
        if (gui instanceof IScreenWrapper wrapper) {
            var guiBase = wrapper.getGui();
            if (clazz.isAssignableFrom(guiBase.getClass())) {
                return (T) guiBase;
            }
        }

        return clazz.isAssignableFrom(gui.getClass()) ? (T) Minecraft.getMinecraft().currentScreen : null;
    }

    @Nullable
    public static <T> T getCurrentGuiAs(Class<T> clazz) {
        return Minecraft.getMinecraft().currentScreen == null ? null : getGuiAs(Minecraft.getMinecraft().currentScreen, clazz);
    }

    public static boolean handleClick(String scheme, String path) {
        switch (scheme) {
            case "http", "https" -> {
                String uriStr = scheme + ':' + path;
                try {
                    final var uri = new URI(uriStr);
                    if (Minecraft.getMinecraft().gameSettings.chatLinksPrompt().get()) {
                        final var currentScreen = Minecraft.getMinecraft().currentScreen;
                        Minecraft.getMinecraft().displayGuiScreen(new ConfirmLinkScreen(accepted -> {
                            if (accepted) {
                                Util.getPlatform().openUri(uri);
                            }
                            Minecraft.getMinecraft().displayGuiScreen(currentScreen);
                        }, uriStr, false));
                    } else {
                        Util.getPlatform().openUri(uri);
                    }

                    return true;
                } catch (Exception ex) {
                    logHandleClickFailure(scheme, uriStr, ex);
                    FTBLibrary.LOGGER.warn("handleClick: unexpected exception handling http/https action {}: {}", uriStr, ex.getMessage());
                    return false;
                }
            }
            case "file" -> {
                try {
                    Util.getPlatform().openUri(new URI("file:" + path));
                    return true;
                } catch (Exception ex) {
                    logHandleClickFailure(scheme, path, ex);
                    return false;
                }
            }
            case "command" -> {
                execClientCommand(path, false);
                return true;
            }
            case "custom" -> {
                return trySendCustomClickEvent(path);
            }
            default -> {
                return trySendCustomClickEvent(scheme + ":" + path);
            }
        }
    }

    private static boolean trySendCustomClickEvent(String name) {
        try {
            return CustomClickEvent.TYPE.post(new CustomClickEvent.Data(Identifiers.parse(name)));
        } catch (IdentifierException ex) {
            logHandleClickFailure("custom", name, ex);
            return false;
        }
    }

    private static void logHandleClickFailure(String scheme, String path, Throwable ex) {
        FTBLibrary.LOGGER.warn("handleClick: unexpected exception handling action {} / {}: {}", scheme, path, ex.getMessage());
    }

    public static HolderLookup.Provider registryAccess() {
        return Objects.requireNonNull(Minecraft.getMinecraft().theWorld).registryAccess();
    }

    public static TextureAtlasSprite getStillTexture(Fluid fluid) {
        return Minecraft.getMinecraft().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState())
                .stillMaterial()
                .sprite();
    }

    public static TextureAtlasSprite getStillTexture(FluidStack stack) {
        return getStillTexture(stack.fluid());
    }

    public static int getFluidColor(FluidStack stack) {
        return getFluidColor(stack, null, null);
    }

    public static int getFluidColor(FluidStack stack, @Nullable Level level, @Nullable BlockPos pos) {
        return getFluidColor(stack.fluid(), level, pos);
    }

    public static int getFluidColor(Fluid fluid, @Nullable Level level, @Nullable BlockPos pos) {
        FluidState state = fluid.defaultFluidState();
        FluidModel fluidModel = Minecraft.getMinecraft().getModelManager().getFluidStateModelSet().get(state);
        if (fluidModel.tintSource() == null) {
            return 0xFFFFFFFF;
        }

        if (fluid.isSame(Fluids.WATER)) {
            if (level != null && pos != null) {
                return level.getBiome(pos).value().getWaterColor();
            }

            return 0x3F76E4; // default water color, used when not in world or biome is missing
        }

        return fluidModel.tintSource().color(state.createLegacyBlock());
    }

    public static Level getClientLevel() {
        return Objects.requireNonNull(Minecraft.getMinecraft().theWorld);
    }

    public static EntityPlayer getClientPlayer() {
        return Objects.requireNonNull(Minecraft.getMinecraft().thePlayer);
    }

    public static Optional<EntityPlayer> getOptionalClientPlayer() {
        return Optional.ofNullable(Minecraft.getMinecraft().thePlayer);
    }

    public static String getCurrentLanguageCode() {
        return Minecraft.getMinecraft().gameSettings.languageCode;
    }

    public static void rebuildAllCreativeTabsIfNeeded() {
        creativeTabDisplayParams().ifPresent(params -> {
            if (CreativeModeTabs.tryRebuildTabContents(params.enabledFeatures(), params.hasPermissions(), params.holders())) {
                // must rebuild search trees now - https://github.com/FTBTeam/FTB-Mods-Issues/issues/2277
                List<ItemStack> list = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
                var trees = Objects.requireNonNull(Minecraft.getMinecraft().thePlayer).connection.searchTrees();
                trees.updateCreativeTooltips(ClientUtils.registryAccess(), list);
                trees.updateCreativeTags(list);

                FTBLibrary.LOGGER.debug("creative tabs rebuilt, search tab now has {} items", list.size());
            }
        });
    }

    private static Optional<CreativeModeTab.ItemDisplayParameters> creativeTabDisplayParams() {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            return Optional.of(new CreativeModeTab.ItemDisplayParameters(player.connection.enabledFeatures(), Minecraft.getMinecraft().gameSettings.operatorItemsTab().get(), player.level().registryAccess()));
        }
        return Optional.empty();
    }
}
