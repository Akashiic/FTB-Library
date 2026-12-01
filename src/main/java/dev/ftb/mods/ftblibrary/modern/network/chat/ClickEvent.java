package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.net.URI;

/**
 * The modern {@code ClickEvent} (MC 26.1): one record per action. {@link #toVanilla()} maps it to 1.7.10's
 * {@link net.minecraft.event.ClickEvent}; 1.7.10 chat has no "copy to clipboard" nor "change page", so those
 * become "suggest command" (the text lands in the chat box) and nothing.
 */
public interface ClickEvent {

    Action action();

    net.minecraft.event.ClickEvent toVanilla();

    enum Action {

        OPEN_URL("open_url"),
        OPEN_FILE("open_file"),
        RUN_COMMAND("run_command"),
        SUGGEST_COMMAND("suggest_command"),
        CHANGE_PAGE("change_page"),
        COPY_TO_CLIPBOARD("copy_to_clipboard");

        private final String name;

        Action(String name) {
            this.name = name;
        }

        public String getSerializedName() {
            return name;
        }

        public static Action byName(String name) {
            for (Action a : values()) {
                if (a.name.equals(name)) {
                    return a;
                }
            }
            return null;
        }
    }

    /** The value as the codec writes it. */
    String valueString();

    static ClickEvent of(Action action, String value) {
        switch (action) {
            case OPEN_URL:
                return new OpenUrl(URI.create(value));
            case OPEN_FILE:
                return new OpenFile(value);
            case RUN_COMMAND:
                return new RunCommand(value);
            case SUGGEST_COMMAND:
                return new SuggestCommand(value);
            case CHANGE_PAGE:
                return new ChangePage(Integer.parseInt(value));
            case COPY_TO_CLIPBOARD:
            default:
                return new CopyToClipboard(value);
        }
    }

    record OpenUrl(URI uri) implements ClickEvent {

        @Override
        public Action action() {
            return Action.OPEN_URL;
        }

        @Override
        public String valueString() {
            return uri.toString();
        }

        @Override
        public net.minecraft.event.ClickEvent toVanilla() {
            return new net.minecraft.event.ClickEvent(net.minecraft.event.ClickEvent.Action.OPEN_URL, uri.toString());
        }
    }

    record OpenFile(String path) implements ClickEvent {

        @Override
        public Action action() {
            return Action.OPEN_FILE;
        }

        @Override
        public String valueString() {
            return path;
        }

        @Override
        public net.minecraft.event.ClickEvent toVanilla() {
            return new net.minecraft.event.ClickEvent(net.minecraft.event.ClickEvent.Action.OPEN_FILE, path);
        }
    }

    record RunCommand(String command) implements ClickEvent {

        @Override
        public Action action() {
            return Action.RUN_COMMAND;
        }

        @Override
        public String valueString() {
            return command;
        }

        /** Modern run_command values have no leading slash; 1.7.10 sends the value as a chat line. */
        @Override
        public net.minecraft.event.ClickEvent toVanilla() {
            return new net.minecraft.event.ClickEvent(
                net.minecraft.event.ClickEvent.Action.RUN_COMMAND,
                command.startsWith("/") ? command : "/" + command);
        }
    }

    record SuggestCommand(String command) implements ClickEvent {

        @Override
        public Action action() {
            return Action.SUGGEST_COMMAND;
        }

        @Override
        public String valueString() {
            return command;
        }

        @Override
        public net.minecraft.event.ClickEvent toVanilla() {
            return new net.minecraft.event.ClickEvent(net.minecraft.event.ClickEvent.Action.SUGGEST_COMMAND, command);
        }
    }

    record ChangePage(int page) implements ClickEvent {

        @Override
        public Action action() {
            return Action.CHANGE_PAGE;
        }

        @Override
        public String valueString() {
            return Integer.toString(page);
        }

        @Override
        public net.minecraft.event.ClickEvent toVanilla() {
            return null;
        }
    }

    record CopyToClipboard(String value) implements ClickEvent {

        @Override
        public Action action() {
            return Action.COPY_TO_CLIPBOARD;
        }

        @Override
        public String valueString() {
            return value;
        }

        @Override
        public net.minecraft.event.ClickEvent toVanilla() {
            return new net.minecraft.event.ClickEvent(net.minecraft.event.ClickEvent.Action.SUGGEST_COMMAND, value);
        }
    }
}
