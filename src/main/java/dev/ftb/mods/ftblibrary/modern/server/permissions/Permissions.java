package dev.ftb.mods.ftblibrary.modern.server.permissions;

/** The modern command permission levels (MC 26.1 {@code Permissions}), as 1.7.10's numeric op levels. */
public final class Permissions {

    public static final int COMMANDS_ALL = 0;
    public static final int COMMANDS_MODERATOR = 1;
    public static final int COMMANDS_GAMEMASTER = 2;
    public static final int COMMANDS_ADMIN = 3;
    public static final int COMMANDS_OWNER = 4;

    private Permissions() {}
}
