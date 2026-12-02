package dev.ftb.mods.ftblibrary;

import static dev.ftb.mods.ftblibrary.modern.commands.Commands.literal;

import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.WorldInfo;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;

import dev.ftb.mods.ftblibrary.config.FTBLibraryClientConfig;
import dev.ftb.mods.ftblibrary.config.FTBLibraryServerConfig;
import dev.ftb.mods.ftblibrary.modern.commands.CommandSourceStack;
import dev.ftb.mods.ftblibrary.modern.server.permissions.Permissions;
import dev.ftb.mods.ftblibrary.net.EditConfigPacket;
import dev.ftb.mods.ftblibrary.platform.network.Server2PlayNetworking;
import dev.ftb.mods.ftblibrary.util.ModUtils;

/** {@code /ftblibrary}. Not ported: {@code nbtedit} (upstream's NBT editor) and the dev test screen. */
public class FTBLibraryCommands {

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        var command = literal(FTBLibrary.MOD_ID).then(
            literal("gamemode").requires(
                source -> source.permissions()
                    .hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .executes(context -> {
                    var player = context.getSource()
                        .getPlayerOrException();
                    player.setGameType(
                        player.capabilities.isCreativeMode ? WorldSettings.GameType.SURVIVAL
                            : WorldSettings.GameType.CREATIVE);
                    return Command.SINGLE_SUCCESS;
                }))
            .then(
                literal("rain").requires(
                    source -> source.permissions()
                        .hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(context -> {
                        WorldInfo info = context.getSource()
                            .getLevel()
                            .getWorldInfo();
                        info.setRaining(!info.isRaining());
                        return Command.SINGLE_SUCCESS;
                    }))
            .then(
                literal("clientconfig").requires(CommandSourceStack::isPlayer)
                    .executes(context -> {
                        Server2PlayNetworking.send(
                            context.getSource()
                                .getPlayerOrException(),
                            new EditConfigPacket(FTBLibraryClientConfig.KEY));
                        return Command.SINGLE_SUCCESS;
                    }));

        if (ModUtils.isDevMode()) {
            command.then(
                literal("serverconfig").requires(
                    source -> source.permissions()
                        .hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(context -> {
                        Server2PlayNetworking.send(
                            context.getSource()
                                .getPlayerOrException(),
                            new EditConfigPacket(FTBLibraryServerConfig.KEY));
                        return Command.SINGLE_SUCCESS;
                    }));
        }

        dispatcher.register(command);
    }
}
