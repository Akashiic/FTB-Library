package dev.ftb.mods.ftblibrary.client;

import java.util.ArrayList;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.api.event.client.AllowChatCommandEvent;
import dev.ftb.mods.ftblibrary.api.event.client.CustomClickEvent;
import dev.ftb.mods.ftblibrary.api.event.client.SidebarButtonCreatedEvent;
import dev.ftb.mods.ftblibrary.api.forge.FTBLibraryEvent;
import dev.ftb.mods.ftblibrary.client.gui.SimpleToast;
import dev.ftb.mods.ftblibrary.client.util.ClientPermissions;
import dev.ftb.mods.ftblibrary.client.util.ClientUtils;
import dev.ftb.mods.ftblibrary.config.manager.ConfigManagerClient;
import dev.ftb.mods.ftblibrary.icon.EntityIconLoader;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.world.level.Level;
import dev.ftb.mods.ftblibrary.platform.client.PlatformClient;
import dev.ftb.mods.ftblibrary.platform.event.NativeEventPosting;
import dev.ftb.mods.ftblibrary.sidebar.SidebarButtonManager;
import dev.ftb.mods.ftblibrary.sidebar.SidebarInventoryButtons;

/**
 * Client side of FTB Library: resource listeners (sidebar buttons, entity icons), the Forge events behind upstream's
 * platform-neutral client events, the inventory sidebar, toasts, and the tasks queued with
 * {@link ClientUtils#runLater}.
 */
public final class FTBLibraryClient {

    public static final FTBLibraryClient INSTANCE = new FTBLibraryClient();

    private FTBLibraryClient() {}

    /** From FTB Library's pre-initialisation, on the client only. */
    public void preInit() {
        NativeEventPosting.get()
            .registerEvent(
                SidebarButtonCreatedEvent.Data.class,
                data -> MinecraftForge.EVENT_BUS.post(new FTBLibraryEvent.SidebarButtonCreated(data)));
        NativeEventPosting.get()
            .registerEventWithResult(
                CustomClickEvent.TYPE,
                data -> !MinecraftForge.EVENT_BUS.post(new FTBLibraryEvent.CustomClick(data)));
        // 1.7.10 has no client chat event to veto commands with.
        NativeEventPosting.get()
            .registerEventWithResult(AllowChatCommandEvent.TYPE, data -> true);

        MinecraftForge.EVENT_BUS.register(SidebarInventoryButtons.INSTANCE);
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    /** When loading is complete: client configs are read. */
    public void loadComplete() {
        ConfigManagerClient.onClientStarted(Minecraft.getMinecraft());

        // Registered once client configs are read and every mod's event listeners exist (modern resource reloads run
        // after mod loading). 1.7.10 runs a listener as soon as it is registered, then on every resource reload.
        PlatformClient.get()
            .addResourcePackReloadListeners(
                FTBLibrary.MOD_ID,
                Map.of(
                    FTBLibrary.id("sidebar"),
                    SidebarButtonManager.INSTANCE,
                    FTBLibrary.id("entity_icons"),
                    EntityIconLoader.INSTANCE));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !ClientUtils.RUN_LATER.isEmpty()) {
            for (var runnable : new ArrayList<>(ClientUtils.RUN_LATER)) {
                runnable.run();
            }
            ClientUtils.RUN_LATER.clear();
        }
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        ClientUtils.runLater(() -> {
            Level.clearCache();
            ClientPermissions.setLevel(0);
        });
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL && Minecraft.getMinecraft().currentScreen == null) {
            SimpleToast.renderAll(new GuiGraphics(Minecraft.getMinecraft()));
        }
    }

    @SubscribeEvent
    public void onScreenDrawn(GuiScreenEvent.DrawScreenEvent.Post event) {
        SimpleToast.renderAll(new GuiGraphics(Minecraft.getMinecraft()));
    }
}
