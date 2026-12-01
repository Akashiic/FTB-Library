package dev.ftb.mods.ftblibrary.api.forge;

import cpw.mods.fml.common.eventhandler.Cancelable;
import cpw.mods.fml.common.eventhandler.Event;
import dev.ftb.mods.ftblibrary.api.event.client.CustomClickEvent;
import dev.ftb.mods.ftblibrary.api.event.client.SidebarButtonCreatedEvent;
import dev.ftb.mods.ftblibrary.sidebar.RegisteredSidebarButton;

/**
 * FTB Library's events on Forge's {@code MinecraftForge.EVENT_BUS}, as upstream's NeoForge {@code FTBLibraryEvent}:
 * the platform-neutral event data is posted wrapped in these.
 */
public class FTBLibraryEvent {

    public abstract static class BaseEventWithData<T> extends Event {

        protected final T data;

        protected BaseEventWithData(T data) {
            this.data = data;
        }

        public T getEventData() {
            return data;
        }
    }

    /** A click action ({@code namespace:path}) from a sidebar button or text; cancel it once handled. */
    @Cancelable
    public static class CustomClick extends BaseEventWithData<CustomClickEvent.Data> {

        public CustomClick(CustomClickEvent.Data data) {
            super(data);
        }
    }

    public static class SidebarButtonCreated extends BaseEventWithData<SidebarButtonCreatedEvent.Data> {

        public SidebarButtonCreated(SidebarButtonCreatedEvent.Data data) {
            super(data);
        }

        public RegisteredSidebarButton getButton() {
            return data.button();
        }
    }
}
