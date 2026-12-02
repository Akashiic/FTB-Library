package dev.ftb.mods.ftblibrary.modern.commands;

import java.util.function.Supplier;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.VanillaComponents;
import dev.ftb.mods.ftblibrary.modern.server.permissions.PermissionSet;
import dev.ftb.mods.ftblibrary.modern.world.phys.Vec3;

/**
 * The modern {@code CommandSourceStack} (MC 26.1) over a 1.7.10 {@link ICommandSender}: who runs a Brigadier
 * command, where, with which permission level, and where its feedback goes.
 */
public final class CommandSourceStack {

    public static final SimpleCommandExceptionType ERROR_NOT_PLAYER = new SimpleCommandExceptionType(
        Component.translatable("permissions.requires.player"));
    public static final SimpleCommandExceptionType ERROR_NOT_ENTITY = new SimpleCommandExceptionType(
        Component.translatable("permissions.requires.entity"));

    private final ICommandSender sender;
    private final MinecraftServer server;

    public CommandSourceStack(ICommandSender sender, MinecraftServer server) {
        this.sender = sender;
        this.server = server;
    }

    /** As modern {@code player.createCommandSourceStack()}. */
    public static CommandSourceStack of(EntityPlayerMP player) {
        return new CommandSourceStack(player, player.mcServer);
    }

    /** As modern {@code server.createCommandSourceStack()}: the server console. */
    public static CommandSourceStack of(MinecraftServer server) {
        return new CommandSourceStack(server, server);
    }

    public ICommandSender sender() {
        return sender;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public boolean isPlayer() {
        return sender instanceof EntityPlayerMP;
    }

    public EntityPlayerMP getPlayer() {
        return sender instanceof EntityPlayerMP p ? p : null;
    }

    public EntityPlayerMP getPlayerOrException() throws CommandSyntaxException {
        if (sender instanceof EntityPlayerMP p) {
            return p;
        }
        throw ERROR_NOT_PLAYER.create();
    }

    public Entity getEntity() {
        return sender instanceof Entity e ? e : null;
    }

    public Entity getEntityOrException() throws CommandSyntaxException {
        if (sender instanceof Entity e) {
            return e;
        }
        throw ERROR_NOT_ENTITY.create();
    }

    public WorldServer getLevel() {
        World world = sender.getEntityWorld();
        return world instanceof WorldServer ws ? ws : server.worldServerForDimension(0);
    }

    public Vec3 getPosition() {
        if (sender instanceof Entity e) {
            return new Vec3(e.posX, e.posY, e.posZ);
        }
        ChunkCoordinates c = sender.getPlayerCoordinates();
        return new Vec3(c.posX + 0.5, c.posY, c.posZ + 0.5);
    }

    public String getTextName() {
        return sender.getCommandSenderName();
    }

    public Component getDisplayName() {
        return VanillaComponents.fromVanilla(sender.func_145748_c_());
    }

    /** Op level check, as modern {@code source.permissions().hasPermission(level)}. */
    public PermissionSet permissions() {
        return this::hasPermission;
    }

    public boolean hasPermission(int level) {
        return level <= 0 || sender.canCommandSenderUseCommand(level, "");
    }

    public void sendSuccess(Supplier<Component> message, boolean broadcastToOps) {
        sender.addChatMessage(VanillaComponents.toVanilla(message.get()));
        // 1.7.10 has no "broadcast to admins" for mods' own messages; the sender sees it.
    }

    public void sendFailure(Component message) {
        sender.addChatMessage(
            VanillaComponents.toVanilla(
                message.copy()
                    .withStyle(ChatFormatting.RED)));
    }

    public void sendSystemMessage(Component message) {
        sender.addChatMessage(VanillaComponents.toVanilla(message));
    }
}
