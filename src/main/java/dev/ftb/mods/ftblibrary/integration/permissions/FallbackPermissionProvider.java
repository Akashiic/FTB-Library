package dev.ftb.mods.ftblibrary.integration.permissions;

import net.minecraft.entity.player.EntityPlayerMP;

public class FallbackPermissionProvider implements PermissionProvider {

    @Override
    public int getIntegerPermission(EntityPlayerMP player, String nodeName, int def) {
        return def;
    }

    @Override
    public boolean getBooleanPermission(EntityPlayerMP player, String nodeName, boolean def) {
        return def;
    }

    @Override
    public String getStringPermission(EntityPlayerMP player, String nodeName, String def) {
        return def;
    }

    @Override
    public String getName() {
        return "FALLBACK";
    }
}
