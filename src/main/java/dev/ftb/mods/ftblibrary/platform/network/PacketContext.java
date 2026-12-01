package dev.ftb.mods.ftblibrary.platform.network;

import net.minecraft.entity.player.EntityPlayer;

import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.Env;

/**
 * Where a payload came from. Handlers already run on the game thread (as NeoForge's do by default), so
 * {@link #enqueue} runs its task at once.
 */
public interface PacketContext {

    /** The sender on the server, the client player on the client. */
    EntityPlayer player();

    Env env();

    void reply(CustomPacketPayload payload);

    default void enqueue(Runnable task) {
        task.run();
    }
}
