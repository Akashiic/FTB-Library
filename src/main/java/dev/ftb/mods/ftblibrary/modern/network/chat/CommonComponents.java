package dev.ftb.mods.ftblibrary.modern.network.chat;

/** The modern {@code CommonComponents} (MC 26.1) that the FTB mods use; the keys exist in 1.7.10's language. */
public final class CommonComponents {

    public static final Component EMPTY = Component.empty();
    public static final Component OPTION_ON = Component.translatable("options.on");
    public static final Component OPTION_OFF = Component.translatable("options.off");
    public static final Component GUI_DONE = Component.translatable("gui.done");
    public static final Component GUI_CANCEL = Component.translatable("gui.cancel");
    public static final Component GUI_YES = Component.translatable("gui.yes");
    public static final Component GUI_NO = Component.translatable("gui.no");
    public static final Component GUI_BACK = Component.translatable("gui.back");
    public static final Component ELLIPSIS = Component.literal("...");
    public static final Component SPACE = Component.literal(" ");
    public static final Component NEW_LINE = Component.literal("\n");

    private CommonComponents() {}

    public static MutableComponent optionStatus(boolean value) {
        return (value ? OPTION_ON : OPTION_OFF).copy();
    }

    public static MutableComponent joinForNarration(Component... components) {
        MutableComponent result = Component.empty();
        for (int i = 0; i < components.length; i++) {
            if (i > 0) {
                result.append(SPACE);
            }
            result.append(components[i]);
        }
        return result;
    }
}
