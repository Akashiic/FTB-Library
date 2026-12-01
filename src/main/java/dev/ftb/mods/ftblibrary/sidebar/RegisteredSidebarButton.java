package dev.ftb.mods.ftblibrary.sidebar;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import org.jspecify.annotations.Nullable;

import dev.ftb.mods.ftblibrary.api.sidebar.ButtonOverlayRender;
import dev.ftb.mods.ftblibrary.api.sidebar.SidebarButton;
import dev.ftb.mods.ftblibrary.client.gui.GuiHelper;
import dev.ftb.mods.ftblibrary.client.gui.screens.LoadingScreen;
import dev.ftb.mods.ftblibrary.client.util.ClientUtils;
import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.util.Util;
import dev.ftb.mods.ftblibrary.platform.Platform;

public class RegisteredSidebarButton implements SidebarButton {

    private final SidebarButtonData data;
    private final ResourceLocation id;
    private final String langKey;
    private @Nullable final Component tooltip;
    private final List<ButtonOverlayRender> extraRenderers;
    private @Nullable Supplier<List<Component>> tooltipOverride;
    private BooleanSupplier visible = () -> true;
    private boolean forceHidden = false;

    public RegisteredSidebarButton(ResourceLocation id, SidebarButtonData data) {
        this.id = id;
        this.data = data;
        this.langKey = Util.makeDescriptionId("sidebar_button", id);
        tooltip = net.minecraft.util.StatCollector.canTranslate(langKey + ".tooltip")
            ? Component.translatable(langKey + ".tooltip")
            : null;
        if (data.requiresOp()) {
            addVisibilityCondition(ClientUtils.IS_CLIENT_OP);
        }
        data.requiredMods()
            .ifPresent(
                mods -> addVisibilityCondition(
                    () -> mods.stream()
                        .allMatch(Platform.get()::isModLoaded)));
        extraRenderers = new ArrayList<>();
        if (!data.envCondition()
            .isEmpty()) {
            if (data.envCondition()
                .startsWith("!")) {
                addVisibilityCondition(
                    () -> !System.getenv()
                        .containsKey(
                            data.envCondition()
                                .substring(1)));
            } else {
                addVisibilityCondition(
                    () -> System.getenv()
                        .containsKey(data.envCondition()));
            }
        }
    }

    public SidebarButtonData getData() {
        return data;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    public String getLangKey() {
        return langKey;
    }

    public List<Component> getTooltip(boolean shift) {
        if (tooltipOverride != null) {
            return tooltipOverride.get();
        } else {
            List<Component> tooltips = new ArrayList<>();
            tooltips.add(Component.translatable(langKey));
            if (tooltip != null && shift) {
                tooltips.add(
                    tooltip.copy()
                        .withStyle(ChatFormatting.GRAY));
            }
            Optional<List<Component>> components = shift ? data.shiftTooltip() : data.tooltip();
            components.ifPresent(tooltips::addAll);
            return tooltips;
        }
    }

    public void clickButton(boolean shift) {
        if (data.loadingScreen()) {
            new LoadingScreen(Component.translatable(getLangKey())).openGui();
        }

        boolean canShift = shift && data.shiftClickEvent()
            .isPresent();
        List<String> clickEvents = canShift ? data.shiftClickEvent()
            .get() : data.clickEvents();
        for (String event : clickEvents) {
            GuiHelper.BLANK_GUI.handleClick(event);
        }
    }

    public boolean canSee() {
        return !forceHidden && visible.getAsBoolean();
    }

    public void setForceHidden(boolean forceHidden) {
        this.forceHidden = forceHidden;
    }

    @Override
    public void addVisibilityCondition(BooleanSupplier condition) {
        BooleanSupplier previous = visible;
        visible = () -> previous.getAsBoolean() && condition.getAsBoolean();
    }

    @Override
    public void addOverlayRender(ButtonOverlayRender renderer) {
        extraRenderers.add(renderer);
    }

    @Override
    public void setTooltipOverride(Supplier<List<Component>> tooltipOverride) {
        this.tooltipOverride = tooltipOverride;
    }

    public List<ButtonOverlayRender> getExtraRenderers() {
        return extraRenderers;
    }
}
