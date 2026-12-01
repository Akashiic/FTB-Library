package dev.ftb.mods.ftblibrary.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import dev.ftb.mods.ftblibrary.modern.server.ServerCompat;
import dev.ftb.mods.ftblibrary.net.SyncClientPermissionPacket;
import dev.ftb.mods.ftblibrary.platform.network.Server2PlayNetworking;

/**
 * Keeps each client told of its permission level: at login, and within a second of it changing ({@code /op},
 * {@code /deop}), checked once a second per player.
 */
public final class PermissionLevelTracker {

    public static final PermissionLevelTracker INSTANCE = new PermissionLevelTracker();

    private final Map<UUID, Integer> sent = new ConcurrentHashMap<>();
    private int ticks;

    private PermissionLevelTracker() {}

    public static int levelOf(EntityPlayerMP player) {
        for (int level = ServerCompat.LEVEL_OWNERS; level > 0; level--) {
            if (ServerCompat.hasPermission(player, level)) {
                return level;
            }
        }
        return 0;
    }

    private void sync(EntityPlayerMP player, boolean force) {
        int level = levelOf(player);
        Integer previous = sent.put(player.getUniqueID(), level);
        if (force || previous == null || previous != level) {
            Server2PlayNetworking.send(player, new SyncClientPermissionPacket(level));
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player) {
            sync(player, true);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        sent.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ++ticks % 20 == 0) {
            for (EntityPlayerMP player : ServerCompat.players()) {
                sync(player, false);
            }
        }
    }
}
