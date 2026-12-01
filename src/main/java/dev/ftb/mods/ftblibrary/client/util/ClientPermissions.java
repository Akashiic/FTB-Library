package dev.ftb.mods.ftblibrary.client.util;

/** The client player's permission level as the server last sent it (see {@code SyncClientPermissionPacket}). */
public final class ClientPermissions {

    private static volatile int level = 0;

    private ClientPermissions() {}

    public static int getLevel() {
        return level;
    }

    public static void setLevel(int newLevel) {
        level = newLevel;
    }

    public static boolean hasPermission(int required) {
        return level >= required;
    }
}
