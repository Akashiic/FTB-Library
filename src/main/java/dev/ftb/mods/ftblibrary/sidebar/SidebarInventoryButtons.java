package dev.ftb.mods.ftblibrary.sidebar;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiScreenEvent;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.client.icon.IconHelper;
import dev.ftb.mods.ftblibrary.config.FTBLibraryClientConfig;
import dev.ftb.mods.ftblibrary.config.FTBLibraryClientConfig.SidebarPosition;
import dev.ftb.mods.ftblibrary.modern.client.gui.Font;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.locale.Language;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;

/**
 * The sidebar buttons on the inventory screen, for the TEOF modpack, in two places:
 * <ul>
 * <li>the buttons named by {@link FTBLibraryClientConfig#SIDEBAR_INVENTORY_COLUMN} (FTB Chunks' map and claim
 * manager) as a vertical column at the left of the inventory, under the buttons that AkashInvButtons puts there
 * (Redeem, then Quests 5 px under it); without that mod, at the left edge of the inventory;</li>
 * <li>all the others as upstream's group in a corner of the screen ({@link FTBLibraryClientConfig#SIDEBAR_POSITION},
 * top left by default), 17 px apart in rows, kept off the inventory and under NotEnoughItems' own utility buttons
 * (gamemode, time, rain...) when those are shown. NEI's item and bookmark panels already keep clear of every button
 * of the screen ({@code GuiInfo.hideItemPanelSlot}), so they make room for these.</li>
 * </ul>
 * Upstream draws a single configurable grid (edited by dragging) on every container screen.
 */
public final class SidebarInventoryButtons {

    public static final SidebarInventoryButtons INSTANCE = new SidebarInventoryButtons();

    /** AkashInvButtons' button ids: Quests, then Redeem. */
    private static final int QUESTS_BUTTON_ID = 52334;
    private static final int REDEEM_BUTTON_ID = 987654;
    private static final int FIRST_ID = 0x46544200;
    private static final int SIZE = 16;
    /** AkashInvButtons puts Quests 5 px under Redeem; the column keeps that step. */
    private static final int GAP = 5;
    /** Upstream's {@code SidebarGroupGuiButton.BUTTON_SPACING}. */
    private static final int SPACING = 17;
    private static final int MARGIN = 2;

    private SidebarInventoryButtons() {}

    public static boolean isEnabled() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null && mc.thePlayer != null && FTBLibraryClientConfig.SIDEBAR_ENABLED.get();
    }

    /** Last, so that AkashInvButtons' own buttons (added in the same event) are there to stand under. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!isInventory(event.gui) || !isEnabled()) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<GuiButton> buttons = event.buttonList;
        List<String> columnIds = FTBLibraryClientConfig.SIDEBAR_INVENTORY_COLUMN.get();
        int id = FIRST_ID;
        List<SidebarGuiButton> enabled = SidebarButtonManager.INSTANCE.getEnabledButtonList(true);
        // The column, in the order the config lists it.
        for (String columnId : columnIds) {
            for (SidebarGuiButton button : enabled) {
                if (button.getSidebarButton()
                    .getId()
                    .toString()
                    .equals(columnId)) {
                    buttons.add(new Widget(id++, 0, 0, button, true));
                }
            }
        }
        // The corner group: placed in layoutCorner, again on every frame.
        for (SidebarGuiButton button : enabled) {
            if (!columnIds.contains(
                button.getSidebarButton()
                    .getId()
                    .toString())) {
                buttons.add(new Widget(id++, 0, 0, button, false));
            }
        }
        layoutColumn(event.gui, buttons);
        layoutCorner((GuiContainer) event.gui, buttons);
    }

    /**
     * Lays the corner group out, again on every frame: a button can appear or go ({@code canSee}), and NEI lays its
     * own buttons out after the screen's {@code initGui}.
     */
    @SubscribeEvent
    public void onDrawPre(GuiScreenEvent.DrawScreenEvent.Pre event) {
        if (isInventory(event.gui)) {
            List<GuiButton> buttons = buttonList(event.gui);
            layoutColumn(event.gui, buttons);
            layoutCorner((GuiContainer) event.gui, buttons);
        }
    }

    /** The column, under AkashInvButtons' buttons wherever they are now; hidden buttons leave no gap. */
    private static void layoutColumn(GuiScreen gui, List<GuiButton> buttons) {
        int[] anchor = anchor(gui, buttons);
        int y = anchor[1];
        for (GuiButton b : buttons) {
            if (b instanceof Widget widget && widget.inColumn) {
                widget.visible = widget.button.getSidebarButton()
                    .canSee();
                if (widget.visible) {
                    widget.xPosition = anchor[0];
                    widget.yPosition = y;
                    y += SIZE + GAP;
                } else {
                    widget.xPosition = widget.yPosition = -100;
                }
            }
        }
    }

    private static void layoutCorner(GuiContainer gui, List<GuiButton> buttons) {
        List<Widget> corner = new ArrayList<>();
        int columnX = Integer.MAX_VALUE;
        for (GuiButton b : buttons) {
            if (b instanceof Widget widget) {
                if (!widget.inColumn) {
                    widget.visible = widget.button.getSidebarButton()
                        .canSee();
                }
                if (widget.inColumn) {
                    if (widget.visible) {
                        columnX = Math.min(columnX, widget.xPosition);
                    }
                } else if (widget.visible) {
                    corner.add(widget);
                } else {
                    // NEI's panels keep clear of every button, hidden or not.
                    widget.xPosition = widget.yPosition = -100;
                }
            } else if (b.id == QUESTS_BUTTON_ID || b.id == REDEEM_BUTTON_ID) {
                columnX = Math.min(columnX, b.xPosition);
            }
        }
        if (corner.isEmpty()) {
            return;
        }
        SidebarPosition position = FTBLibraryClientConfig.SIDEBAR_POSITION.get();
        int guiLeft = guiLeft(gui);
        int guiRight = gui.width - guiLeft;
        // Room between the screen's edge and the inventory (and our column, which sits outside it on the left).
        int room = position.isRight() ? gui.width - guiRight - MARGIN * 2 : Math.min(guiLeft, columnX) - MARGIN * 2;
        int perRow = Math.max(1, (room - SIZE) / SPACING + 1);
        int[] neiBand = NeiButtons.band(position.isRight(), position.isBottom(), gui.height);
        int startY = position.isBottom() ? Math.min(gui.height - MARGIN, neiBand[0]) - SIZE
            : Math.max(MARGIN, neiBand[1]);
        for (int i = 0; i < corner.size(); i++) {
            Widget widget = corner.get(i);
            int col = i % perRow;
            int row = i / perRow;
            widget.xPosition = position.isRight() ? gui.width - MARGIN - SIZE - col * SPACING : MARGIN + col * SPACING;
            widget.yPosition = position.isBottom() ? startY - row * SPACING : startY + row * SPACING;
        }
    }

    /** Where the first button of the column goes: under Quests, else under Redeem, else at the inventory's edge. */
    private static int[] anchor(GuiScreen gui, List<GuiButton> buttons) {
        GuiButton below = find(buttons, QUESTS_BUTTON_ID).orElseGet(() -> find(buttons, REDEEM_BUTTON_ID).orElse(null));
        if (below != null) {
            // centred under it, as AkashInvButtons centres Quests under Redeem
            return new int[] { below.xPosition + (below.width - SIZE) / 2, below.yPosition + below.height + GAP };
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

    /** {@code GuiContainer.guiTop}, protected. */
    private static int guiTop(GuiContainer gui) {
        try {
            return ReflectionHelper.getPrivateValue(GuiContainer.class, gui, "field_147009_r", "guiTop");
        } catch (RuntimeException e) {
            return (gui.height - 166) / 2;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<GuiButton> buttonList(GuiScreen gui) {
        return ReflectionHelper.getPrivateValue(GuiScreen.class, gui, "field_146292_n", "buttonList");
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

    @SubscribeEvent
    public void onDrawPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!isInventory(event.gui)) {
            return;
        }
        for (GuiButton b : buttonList(event.gui)) {
            if (b instanceof Widget widget && widget.visible && widget.isHovered(event.mouseX, event.mouseY)) {
                List<FormattedCharSequence> lines = Language.getInstance()
                    .getVisualOrder(
                        new ArrayList<>(
                            widget.button.getSidebarButton()
                                .getTooltip(GuiScreen.isShiftKeyDown())));
                new GuiGraphics(Minecraft.getMinecraft()).renderTooltip(Font.get(), lines, event.mouseX, event.mouseY);
                break;
            }
        }
    }

    /**
     * NotEnoughItems' own buttons in the corners at the left (utility buttons at the top, options and bookmarks at the
     * bottom), read by reflection so that NEI stays optional: the corner group goes past them.
     */
    private static final class NeiButtons {

        private static final String[] FIELDS = { "delete", "rain", "gamemode", "magnet", "heal", "timeButtons",
            "options", "bookmarksButton" };
        private static boolean failed = !Loader.isModLoaded("NotEnoughItems");
        private static Field controlWidgets;
        private static Field[] buttonFields;
        private static Field x, y, w, h;

        /**
         * The vertical band that NEI's visible buttons take in the given corner's half of the screen, as
         * {@code {top, bottom}}; {@code {height, 0}} when there are none. NEI puts nothing of this kind on the right.
         */
        static int[] band(boolean right, boolean bottom, int screenHeight) {
            int[] band = { screenHeight, 0 };
            if (failed || right) {
                return band;
            }
            try {
                if (controlWidgets == null) {
                    Class<?> layout = Class.forName("codechicken.nei.LayoutManager");
                    Class<?> widget = Class.forName("codechicken.nei.Widget");
                    Field cw = layout.getDeclaredField("controlWidgets");
                    cw.setAccessible(true);
                    buttonFields = new Field[FIELDS.length];
                    for (int i = 0; i < FIELDS.length; i++) {
                        buttonFields[i] = layout.getField(FIELDS[i]);
                    }
                    x = widget.getField("x");
                    y = widget.getField("y");
                    w = widget.getField("w");
                    h = widget.getField("h");
                    controlWidgets = cw;
                }
                Set<?> visible = (Set<?>) controlWidgets.get(null);
                for (Field field : buttonFields) {
                    Object value = field.get(null);
                    if (value instanceof Object[]array) {
                        for (Object b : array) {
                            add(band, b, visible, bottom, screenHeight);
                        }
                    } else {
                        add(band, value, visible, bottom, screenHeight);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                failed = true;
                FTBLibrary.LOGGER
                    .warn("Can't read NotEnoughItems' buttons, the sidebar may cover them: {}", e.toString());
            }
            return band;
        }

        private static void add(int[] band, Object button, Set<?> visible, boolean bottom, int screenHeight)
            throws IllegalAccessException {
            if (button == null || !visible.contains(button)) {
                return;
            }
            int top = y.getInt(button);
            int end = top + h.getInt(button);
            if (w.getInt(button) <= 0 || (top >= screenHeight / 2) != bottom) {
                return;
            }
            band[0] = Math.min(band[0], top - MARGIN);
            band[1] = Math.max(band[1], end + MARGIN);
        }
    }

    /** One sidebar button: its icon, a highlight when hovered, and the button's overlays (counters...). */
    private static final class Widget extends GuiButton {

        private final SidebarGuiButton button;
        private final boolean inColumn;

        Widget(int id, int x, int y, SidebarGuiButton button, boolean inColumn) {
            super(id, x, y, SIZE, SIZE, "");
            this.button = button;
            this.inColumn = inColumn;
        }

        boolean isHovered(int mouseX, int mouseY) {
            return mouseX >= xPosition && mouseY >= yPosition
                && mouseX < xPosition + width
                && mouseY < yPosition + height;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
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
