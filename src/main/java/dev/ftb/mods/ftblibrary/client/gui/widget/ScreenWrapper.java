package dev.ftb.mods.ftblibrary.client.gui.widget;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import dev.ftb.mods.ftblibrary.client.gui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.client.gui.input.Key;
import dev.ftb.mods.ftblibrary.client.gui.input.MouseButton;
import dev.ftb.mods.ftblibrary.modern.client.gui.GuiGraphics;
import dev.ftb.mods.ftblibrary.modern.client.input.CharacterEvent;
import dev.ftb.mods.ftblibrary.modern.client.input.KeyEvent;
import dev.ftb.mods.ftblibrary.util.TooltipList;

/**
 * Hosts a {@link BaseScreen} in 1.7.10's {@link GuiScreen}. 1.7.10 delivers raw LWJGL events; they are turned here
 * into the modern ones the widgets expect: presses, releases (keys and buttons), drags with deltas, wheel notches as
 * scroll amounts, and typed characters apart from key presses.
 */
public class ScreenWrapper extends GuiScreen implements IScreenWrapper {

    private final BaseScreen wrappedGui;
    private final TooltipList tooltipList;
    private GuiGraphics graphics;
    private int heldButton = -1;
    private int lastMouseX;
    private int lastMouseY;

    public ScreenWrapper(BaseScreen wrappedGui) {
        this.wrappedGui = wrappedGui;
        tooltipList = new TooltipList();
    }

    private GuiGraphics graphics() {
        if (graphics == null) {
            graphics = new GuiGraphics(mc);
        }
        return graphics;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        wrappedGui.initGui();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return wrappedGui.doesGuiPauseGame();
    }

    // ---- mouse ----------------------------------------------------------------------------------------------------

    @Override
    public void handleMouseInput() {
        int x = Mouse.getEventX() * width / mc.displayWidth;
        int y = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        int button = Mouse.getEventButton();
        int wheel = Mouse.getEventDWheel();
        wrappedGui.updateMouseOver(x, y);

        if (button >= 0) {
            if (Mouse.getEventButtonState()) {
                heldButton = button;
                onMousePressed(button);
            } else {
                if (button == heldButton) {
                    heldButton = -1;
                }
                wrappedGui.mouseReleased(MouseButton.get(button));
            }
        } else if (heldButton >= 0 && (x != lastMouseX || y != lastMouseY)) {
            wrappedGui.mouseDragged(heldButton, x - lastMouseX, y - lastMouseY);
        }

        if (wheel != 0) {
            // Modern scroll amounts are notches, positive upwards; LWJGL 2 gives multiples of 120.
            wrappedGui.mouseScrolled(x, y, 0, Math.signum(wheel));
        }

        lastMouseX = x;
        lastMouseY = y;
    }

    private void onMousePressed(int button) {
        if (button == MouseButton.BACK.id) {
            wrappedGui.onBack();
        } else {
            wrappedGui.mousePressed(MouseButton.get(button));
        }
    }

    // ---- keyboard -------------------------------------------------------------------------------------------------

    @Override
    public void handleKeyboardInput() {
        KeyEvent event = KeyEvent.current();
        char c = Keyboard.getEventCharacter();
        if (Keyboard.getEventKeyState()) {
            if (event.key() != Keyboard.KEY_NONE) {
                onKeyPressed(new Key(event));
            }
            // Characters come with the press in LWJGL 2; modern code gets them as separate events.
            if (c >= ' ' && c != 127 && wrappedGui.getGui() == wrappedGui && mc.currentScreen == this) {
                wrappedGui.charTyped(new CharacterEvent(c, event.modifiers()));
            }
        } else if (event.key() != Keyboard.KEY_NONE) {
            wrappedGui.keyReleased(new Key(event));
        }
        mc.func_152348_aa();
    }

    private void onKeyPressed(Key key) {
        if (wrappedGui.keyPressed(key)) {
            return;
        }
        if (key.backspace()) {
            wrappedGui.onBack();
        } else if (wrappedGui.onClosedByKey(key)) {
            if (wrappedGui.shouldCloseOnEsc()) {
                wrappedGui.closeGui(true);
            }
        }
    }

    // ---- drawing --------------------------------------------------------------------------------------------------

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        GuiGraphics g = graphics();
        if (wrappedGui.drawDefaultBackground(g)) {
            drawDefaultBackground();
        }

        wrappedGui.updateGui(mouseX, mouseY, partialTicks);
        int x = wrappedGui.getX();
        int y = wrappedGui.getY();
        int w = wrappedGui.width;
        int h = wrappedGui.height;
        var theme = wrappedGui.getTheme();

        wrappedGui.draw(g, theme, x, y, w, h);
        wrappedGui.drawForeground(g, theme, x, y, w, h);
        wrappedGui.drawModalPanels(g, theme);
        wrappedGui.addMouseOverText(tooltipList);

        if (!tooltipList.shouldRender()) {
            wrappedGui.getIngredientUnderMouse()
                .ifPresent(underMouse -> {
                    if (underMouse.tooltip() && underMouse.ingredient() instanceof ItemStack stack
                        && stack.getItem() != null) {
                        renderToolTip(stack, mouseX, mouseY);
                    }
                });
        } else {
            g.setComponentTooltipForNextFrame(theme.getFont(), tooltipList.getLines(), mouseX, Math.max(mouseY, 18));
        }
        g.renderDeferredElements();
        tooltipList.reset();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        wrappedGui.tick();
    }

    @Override
    public BaseScreen getGui() {
        return wrappedGui;
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        wrappedGui.onClosed();
        super.onGuiClosed();
    }
}
