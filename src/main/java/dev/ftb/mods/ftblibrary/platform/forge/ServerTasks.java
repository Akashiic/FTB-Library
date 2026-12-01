package dev.ftb.mods.ftblibrary.platform.forge;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Work handed to the server thread, run at the start of the next server tick (1.7.10's server has no task queue of its
 * own, unlike the client's {@code Minecraft#func_152344_a}).
 */
public final class ServerTasks {

    public static final ServerTasks INSTANCE = new ServerTasks();

    private final Queue<Runnable> tasks = new ConcurrentLinkedQueue<>();

    private ServerTasks() {}

    public static void schedule(Runnable task) {
        INSTANCE.tasks.add(task);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            Runnable task;
            while ((task = tasks.poll()) != null) {
                task.run();
            }
        }
    }
}
