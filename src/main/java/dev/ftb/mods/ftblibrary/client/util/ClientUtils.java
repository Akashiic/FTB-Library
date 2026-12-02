package dev.ftb.mods.ftblibrary.client.util;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.ClientCommandHandler;

import org.jspecify.annotations.Nullable;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.api.event.client.AllowChatCommandEvent;
import dev.ftb.mods.ftblibrary.api.event.client.CustomClickEvent;
import dev.ftb.mods.ftblibrary.client.gui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.modern.server.ServerCompat;
import dev.ftb.mods.ftblibrary.modern.util.Util;

public class ClientUtils {

    /** The client player is at least a game master (level 2), as the server last told us. */
    public static final BooleanSupplier IS_CLIENT_OP = () -> Minecraft.getMinecraft().thePlayer != null
        && ClientPermissions.hasPermission(ServerCompat.LEVEL_GAMEMASTERS);

    public static final List<Runnable> RUN_LATER = new ArrayList<>();

    /** Runs a command as the player typed it: Forge client commands first, else it goes to the server. */
    public static void execClientCommand(String command, boolean printChat) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!command.isEmpty() && mc.thePlayer != null) {
            if (AllowChatCommandEvent.TYPE.post(new AllowChatCommandEvent.Data(command))) {
                String withSlash = command.startsWith("/") ? command : "/" + command;
                if (printChat) {
                    mc.ingameGUI.getChatGUI()
                        .addToSentMessages(withSlash);
                }
                if (ClientCommandHandler.instance.executeCommand(mc.thePlayer, withSlash) == 0) {
                    mc.thePlayer.sendChatMessage(withSlash);
                }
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
        return Minecraft.getMinecraft().currentScreen == null ? null
            : getGuiAs(Minecraft.getMinecraft().currentScreen, clazz);
    }

    public static boolean handleClick(String scheme, String path) {
        switch (scheme) {
            case "http", "https" -> {
                String uriStr = scheme + ':' + path;
                try {
                    final var uri = new URI(uriStr);
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.gameSettings.chatLinksPrompt) {
                        final var currentScreen = mc.currentScreen;
                        mc.displayGuiScreen(new GuiConfirmOpenLink((accepted, id) -> {
                            if (accepted) {
                                Util.getPlatform()
                                    .openUri(uri);
                            }
                            mc.displayGuiScreen(currentScreen);
                        }, uriStr, 0, false));
                    } else {
                        Util.getPlatform()
                            .openUri(uri);
                    }

                    return true;
                } catch (Exception ex) {
                    logHandleClickFailure(scheme, uriStr, ex);
                    return false;
                }
            }
            case "file" -> {
                try {
                    Util.getPlatform()
                        .openUri(new URI("file:" + path));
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
        var id = Identifiers.tryParse(name);
        if (id == null) {
            logHandleClickFailure("custom", name, new IllegalArgumentException("invalid id"));
            return false;
        }
        return CustomClickEvent.TYPE.post(new CustomClickEvent.Data(id));
    }

    private static void logHandleClickFailure(String scheme, String path, Throwable ex) {
        FTBLibrary.LOGGER
            .warn("handleClick: unexpected exception handling action {} / {}: {}", scheme, path, ex.getMessage());
    }

    public static WorldClient getClientLevel() {
        return Objects.requireNonNull(Minecraft.getMinecraft().theWorld);
    }

    public static EntityClientPlayerMP getClientPlayer() {
        return Objects.requireNonNull(Minecraft.getMinecraft().thePlayer);
    }

    public static Optional<EntityPlayer> getOptionalClientPlayer() {
        return Optional.ofNullable(Minecraft.getMinecraft().thePlayer);
    }

    public static String getCurrentLanguageCode() {
        return Minecraft.getMinecraft().gameSettings.language;
    }
}
