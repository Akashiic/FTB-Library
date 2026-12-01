package dev.ftb.mods.ftblibrary.modern.network.protocol;

import net.minecraft.util.ResourceLocation;

/**
 * The modern {@code CustomPacketPayload} (MC 26.1): a packet record that knows its type. In 1.7.10 the payloads of a
 * mod travel on one FML channel named after the mod, each prefixed with its type id (see
 * {@link dev.ftb.mods.ftblibrary.platform.forge.ForgeNetworking}).
 */
public interface CustomPacketPayload {

    Type<? extends CustomPacketPayload> type();

    static <T extends CustomPacketPayload> Type<T> createType(String id) {
        return new Type<>(new ResourceLocation(id));
    }

    record Type<T extends CustomPacketPayload> (ResourceLocation id) {}
}
