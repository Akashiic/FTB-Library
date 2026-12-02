package dev.ftb.mods.ftblibrary.api.event.client;

import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

import dev.ftb.mods.ftblibrary.platform.event.TypedEvent;

@FunctionalInterface
public interface CustomClickEvent extends Predicate<CustomClickEvent.Data> {

    TypedEvent<Data, Boolean> TYPE = TypedEvent.ofBoolean(Data.class);

    record Data(ResourceLocation id) {}
}
