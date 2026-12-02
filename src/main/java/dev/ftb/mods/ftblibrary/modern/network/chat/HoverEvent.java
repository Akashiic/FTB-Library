package dev.ftb.mods.ftblibrary.modern.network.chat;

/** The modern {@code HoverEvent} (MC 26.1); only "show text" is used by the FTB mods. */
public interface HoverEvent {

    Action action();

    net.minecraft.event.HoverEvent toVanilla();

    enum Action {

        SHOW_TEXT("show_text");

        private final String name;

        Action(String name) {
            this.name = name;
        }

        public String getSerializedName() {
            return name;
        }
    }

    record ShowText(Component value) implements HoverEvent {

        @Override
        public Action action() {
            return Action.SHOW_TEXT;
        }

        @Override
        public net.minecraft.event.HoverEvent toVanilla() {
            return new net.minecraft.event.HoverEvent(
                net.minecraft.event.HoverEvent.Action.SHOW_TEXT,
                VanillaComponents.toVanilla(value));
        }
    }
}
