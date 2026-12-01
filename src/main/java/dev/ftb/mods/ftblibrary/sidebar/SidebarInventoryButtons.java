package dev.ftb.mods.ftblibrary.sidebar;

import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiScreenEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import dev.ftb.mods.ftblibrary.client.icon.IconHelper;
import dev.ftb.mods.ftblibrary.config.FTBLibraryClientConfig;
import dev.ftb.mods.ftblibrary.modern.client.gui.Font;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.locale.Language;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

/**
 * The sidebar buttons as a vertical column on the inventory screen, for the TEOF modpack: under the buttons that
 * AkashInvButtons puts at the left of the inventory (Redeem, then Quests, 16x16 with a 2 px gap), continuing their
 * column; without that mod, at the left edge of the inventory. Upstream draws a configurable grid at the top left of
 * every container screen instead.
 */
public final class SidebarInventoryButtons {

    public static final SidebarInventoryButtons INSTANCE = new SidebarInventoryButtons();

    /** AkashInvButtons' button ids: Quests, then Redeem. */
    private static final int QUESTS_BUTTON_ID = 52334;
    private static final int REDEEM_BUTTON_ID = 987654;
    private static final int FIRST_ID = 0x46544200;
    private static final int SIZE = 16;
    private static final int GAP = 2;

    private SidebarInventoryButtons() {}

    public static boolean isEnabled() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null && mc.thePlayer != null && FTBLibraryClientConfig.SIDEBAR_ENABLED.get();
    }

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!isInventory(event.gui) || !isEnabled()) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<GuiButton> buttons = event.buttonList;
        int[] anchor = anchor(event.gui, buttons);
        int x = anchor[0];
        int y = anchor[1];
        int id = FIRST_ID;
        for (SidebarGuiButton button : SidebarButtonManager.INSTANCE.getEnabledButtonList(false)) {
            buttons.add(new Widget(id++, x, y, button));
            y += SIZE + GAP;
        }
    }

    /** Where the first of our buttons goes: under Quests, else under Redeem, else at the inventory's left edge. */
    private static int[] anchor(GuiScreen gui, List<GuiButton> buttons) {
        GuiButton below = find(buttons, QUESTS_BUTTON_ID).orElseGet(() -> find(buttons, REDEEM_BUTTON_ID).orElse(null));
        if (below != null) {
            return new int[] { below.xPosition, below.yPosition + below.height + GAP };
        }
        int guiLeft = guiLeft((GuiContainer) gui);
        int guiTop = guiTop((GuiContainer) gui);
        return new int[] { guiLeft - SIZE - 4, guiTop + 4 };
    }

    private static Optional<GuiButton> find(List<GuiButton> buttons, int id) {
        return buttons.stream()
            .filter(b -> b.id == id)
            .findFirst();
    }

    /** {@code GuiContainer.guiLeft}, protected: potion effects shift the inventory right. */
    private static int guiLeft(GuiContainer gui) {
        try {
            return ReflectionHelper.getPrivateValue(GuiContainer.class, gui, "field_147003_i", "guiLeft");
        } catch (RuntimeException e) {
            return (gui.width - 176) / 2;
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.button instanceof Widget widget) {
            widget.button.getSidebarButton()
                .clickButton(GuiScreen.isShiftKeyDown());
            event.setCanceled(true);
        }
    }

    /** The survival and creative inventories (upstream: {@code InventoryScreen} and the creative screen). */
    private static boolean isInventory(GuiScreen gui) {
        return gui instanceof GuiInventory || gui instanceof GuiContainerCreative;
    }

    /** {@code GuiContainer.guiTop}, protected. */
    private static int guiTop(GuiContainer gui) {
        try {
            return ReflectionHelper.getPrivateValue(GuiContainer.class, gui, "field_147009_r", "guiTop");
        } catch (Exception e) {
            return (gui.height - 166) / 2;
        }
    }

    @SubscribeEvent
    public void onDrawPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!isInventory(event.gui)) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<GuiButton> buttons = ReflectionHelper
            .getPrivateValue(GuiScreen.class, event.gui, "field_146292_n", "buttonList");
        for (GuiButton b : buttons) {
            if (b instanceof Widget widget && widget.visible && widget.isHovered(event.mouseX, event.mouseY)) {
                List<FormattedCharSequence> lines = Language.getInstance()
                    .getVisualOrder(
                        new java.util.ArrayList<>(
                            widget.button.getSidebarButton()
                                .getTooltip(GuiScreen.isShiftKeyDown())));
                new GuiGraphics(Minecraft.getMinecraft()).renderTooltip(Font.get(), lines, event.mouseX, event.mouseY);
                break;
            }
        }
    }

    /** One sidebar button: its icon, a highlight when hovered, and the button's overlays (counters...). */
    private static final class Widget extends GuiButton {

        private final SidebarGuiButton button;

        Widget(int id, int x, int y, SidebarGuiButton button) {
            super(id, x, y, SIZE, SIZE, "");
            this.button = button;
        }

        boolean isHovered(int mouseX, int mouseY) {
            return mouseX >= xPosition && mouseY >= yPosition
                && mouseX < xPosition + width
                && mouseY < yPosition + height;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            visible = button.getSidebarButton()
                .canSee();
            if (!visible) {
                return;
            }
            GuiGraphics graphics = new GuiGraphics(mc);
            IconHelper.renderIcon(
                button.getSidebarButton()
                    .getData()
                    .icon(),
                graphics,
                xPosition,
                yPosition,
                SIZE,
                SIZE);
            if (isHovered(mouseX, mouseY)) {
                graphics.fill(xPosition, yPosition, xPosition + SIZE, yPosition + SIZE, 0x33FFFFFF);
            }
            if (!button.getSidebarButton()
                .getExtraRenderers()
                .isEmpty()) {
                graphics.pose()
                    .pushMatrix();
                graphics.pose()
                    .translate(xPosition, yPosition);
                button.getSidebarButton()
                    .getExtraRenderers()
                    .forEach(r -> r.render(graphics, Font.get(), SIZE));
                graphics.pose()
                    .popMatrix();
            }
        }
    }
}
