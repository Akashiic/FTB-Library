package dev.ftb.mods.ftblibrary.integration.permissions;

import net.minecraft.entity.player.EntityPlayerMP;

public interface PermissionProvider {

    int getIntegerPermission(EntityPlayerMP player, String nodeName, int def);

    boolean getBooleanPermission(EntityPlayerMP player, String nodeName, boolean def);

    String getStringPermission(EntityPlayerMP player, String nodeName, String def);

    String getName();
}
