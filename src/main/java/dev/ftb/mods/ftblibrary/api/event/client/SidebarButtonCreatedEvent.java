package dev.ftb.mods.ftblibrary.api.event.client;

import java.util.function.Consumer;

import dev.ftb.mods.ftblibrary.sidebar.RegisteredSidebarButton;

@FunctionalInterface
public interface SidebarButtonCreatedEvent extends Consumer<SidebarButtonCreatedEvent.Data> {

    record Data(RegisteredSidebarButton button) {}
}
