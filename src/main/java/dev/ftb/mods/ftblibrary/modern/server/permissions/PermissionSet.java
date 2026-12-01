package dev.ftb.mods.ftblibrary.modern.server.permissions;

/** The modern {@code PermissionSet} reduced to 1.7.10's op level. */
@FunctionalInterface
public interface PermissionSet {

    boolean hasPermission(int level);
}
