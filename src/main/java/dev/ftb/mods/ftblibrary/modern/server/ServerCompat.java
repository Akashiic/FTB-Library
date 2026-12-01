package dev.ftb.mods.ftblibrary.modern.server;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import com.mojang.authlib.GameProfile;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.MutableComponent;
import dev.ftb.mods.ftblibrary.modern.network.chat.VanillaComponents;
import dev.ftb.mods.ftblibrary.modern.server.players.NameAndId;
import dev.ftb.mods.ftblibrary.net.OverlayMessagePacket;
import dev.ftb.mods.ftblibrary.platform.network.Server2PlayNetworking;

/**
 * Modern server and player calls that 1.7.10 spells differently, in one place: the player list, permission levels
 * (0 to 4, as modern {@code Permissions}), chat messages with modern components.
 */
public final class ServerCompat {

    /** Modern permission levels ({@code net.minecraft.server.permissions.Permissions}). */
    public static final int LEVEL_ALL = 0;
    public static final int LEVEL_MODERATORS = 1;
    public static final int LEVEL_GAMEMASTERS = 2;
    public static final int LEVEL_ADMINS = 3;
    public static final int LEVEL_OWNERS = 4;

    private ServerCompat() {}

    public static MinecraftServer server() {
        return MinecraftServer.getServer();
    }

    @SuppressWarnings("unchecked")
    public static List<EntityPlayerMP> players(MinecraftServer server) {
        return server == null ? List.of() : (List<EntityPlayerMP>) server.getConfigurationManager().playerEntityList;
    }

    public static List<EntityPlayerMP> players() {
        return players(server());
    }

    public static EntityPlayerMP player(MinecraftServer server, UUID id) {
        for (EntityPlayerMP p : players(server)) {
            if (p.getUniqueID()
                .equals(id)) {
                return p;
            }
        }
        return null;
    }

    public static EntityPlayerMP player(MinecraftServer server, String name) {
        return server == null ? null
            : server.getConfigurationManager()
                .func_152612_a(name);
    }

    /**
     * As modern {@code player.permissions().hasPermission(level)}: op level, or the single-player owner with cheats.
     */
    public static boolean hasPermission(EntityPlayer player, int level) {
        return level <= 0 || player.canCommandSenderUseCommand(level, "");
    }

    public static void sendSystemMessage(EntityPlayer player, Component message) {
        player.addChatComponentMessage(VanillaComponents.toVanilla(message));
    }

    /**
     * Modern {@code displayClientMessage}: with {@code actionBar}, the message is shown above the hotbar (1.7.10 has no
     * packet for it: FTB Library's {@code OverlayMessagePacket}); otherwise it goes to chat.
     */
    public static void displayClientMessage(EntityPlayer player, Component message, boolean actionBar) {
        if (actionBar && player instanceof EntityPlayerMP sp) {
            Server2PlayNetworking.send(sp, new OverlayMessagePacket(message));
        } else {
            sendSystemMessage(player, message);
        }
    }

    public static String name(EntityPlayer player) {
        return player.getGameProfile()
            .getName();
    }

    /** Modern {@code Player#getName()}: the profile name as a literal component. */
    public static MutableComponent nameComponent(EntityPlayer player) {
        return Component.literal(name(player));
    }

    /**
     * Modern {@code server.isSingleplayerOwner(nameAndId)}: the owner of an integrated server (SSP, or open to LAN).
     */
    public static boolean isSingleplayerOwner(MinecraftServer server, EntityPlayer player) {
        return !server.isDedicatedServer() && name(player).equals(server.getServerOwner());
    }

    /**
     * Modern {@code server.services().nameToIdCache().get(id)}: the server's profile cache ({@code usercache.json}).
     */
    public static Optional<NameAndId> cachedProfile(MinecraftServer server, UUID id) {
        GameProfile profile = server.func_152358_ax() // getPlayerProfileCache
            .func_152652_a(id); // getProfileByUUID
        return profile == null || profile.getName() == null ? Optional.empty() : Optional.of(new NameAndId(profile));
    }

    /** Modern {@code server.services().nameToIdCache().get(name)}. */
    public static Optional<NameAndId> cachedProfile(MinecraftServer server, String name) {
        // 1.7.10's cache throws for a blank name (GameProfile refuses it); only player-name-like strings are asked for
        if (name == null || name.isEmpty() || name.length() > 16 || !name.matches("[A-Za-z0-9_]+")) {
            return Optional.empty();
        }
        GameProfile profile;
        try {
            profile = server.func_152358_ax() // getPlayerProfileCache
                .func_152655_a(name); // getGameProfileForUsername (looks the name up online when not cached)
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        return profile == null || profile.getId() == null ? Optional.empty() : Optional.of(new NameAndId(profile));
    }
}
