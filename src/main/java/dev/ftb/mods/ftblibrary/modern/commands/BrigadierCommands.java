package dev.ftb.mods.ftblibrary.modern.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.CommandNode;

import cpw.mods.fml.common.event.FMLServerStartingEvent;
import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.VanillaComponents;

/**
 * Runs the upstream Brigadier command trees on 1.7.10. Mods hand their registration code to {@link #register}; at
 * server start a dispatcher is built and each root literal ({@code /ftbteams}, {@code /ftbchunks}...) becomes one
 * 1.7.10 command, which parses the whole line with Brigadier, completes with Brigadier's suggestions and reports
 * syntax errors the modern way (message and the point where parsing failed).
 */
public final class BrigadierCommands {

    private static final Logger LOGGER = LogManager.getLogger("FTB Library commands");
    private static final List<Consumer<CommandDispatcher<CommandSourceStack>>> REGISTRARS = new ArrayList<>();
    private static CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

    private BrigadierCommands() {}

    public static void register(Consumer<CommandDispatcher<CommandSourceStack>> registrar) {
        REGISTRARS.add(registrar);
    }

    public static CommandDispatcher<CommandSourceStack> dispatcher() {
        return dispatcher;
    }

    /** Called from FTB Library's server starting handler. */
    public static void onServerStarting(FMLServerStartingEvent event) {
        dispatcher = new CommandDispatcher<>();
        for (Consumer<CommandDispatcher<CommandSourceStack>> registrar : REGISTRARS) {
            registrar.accept(dispatcher);
        }
        for (CommandNode<CommandSourceStack> root : dispatcher.getRoot()
            .getChildren()) {
            event.registerServerCommand(new Bridge(root.getName(), event.getServer()));
        }
    }

    private static Component toComponent(Message message) {
        return message instanceof Component c ? c : Component.literal(message.getString());
    }

    /** One root literal as a 1.7.10 command. */
    private static final class Bridge extends CommandBase {

        private final String name;
        private final MinecraftServer server;

        Bridge(String name, MinecraftServer server) {
            this.name = name;
            this.server = server;
        }

        @Override
        public String getCommandName() {
            return name;
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/" + name;
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;
        }

        @Override
        public boolean canCommandSenderUseCommand(ICommandSender sender) {
            CommandNode<CommandSourceStack> node = dispatcher.getRoot()
                .getChild(name);
            return node != null && node.canUse(new CommandSourceStack(sender, server));
        }

        private String line(String[] args) {
            return args.length == 0 ? name : name + " " + String.join(" ", args);
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            CommandSourceStack source = new CommandSourceStack(sender, server);
            String input = line(args);
            try {
                dispatcher.execute(dispatcher.parse(input, source));
            } catch (CommandSyntaxException e) {
                source.sendFailure(toComponent(e.getRawMessage()));
                if (e.getInput() != null && e.getCursor() >= 0) {
                    int cursor = Math.min(
                        e.getInput()
                            .length(),
                        e.getCursor());
                    String before = e.getInput()
                        .substring(Math.max(0, cursor - 10), cursor);
                    Component context = Component.literal((cursor > 10 ? "..." : "") + before)
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                            Component.literal(
                                e.getInput()
                                    .substring(cursor))
                                .withStyle(ChatFormatting.RED, ChatFormatting.UNDERLINE))
                        .append(
                            Component.translatable("command.context.here")
                                .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
                    sender.addChatMessage(VanillaComponents.toVanilla(context));
                }
            } catch (RuntimeException e) {
                LOGGER.error("Command '/{}' failed", input, e);
                source.sendFailure(Component.translatable("commands.generic.exception"));
            }
        }

        @Override
        public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
            CommandSourceStack source = new CommandSourceStack(sender, server);
            String input = line(args);
            ParseResults<CommandSourceStack> parse = dispatcher.parse(input, source);
            Suggestions suggestions = dispatcher.getCompletionSuggestions(parse)
                .join();
            List<String> out = new ArrayList<>();
            int lastWordStart = input.lastIndexOf(' ') + 1;
            for (Suggestion s : suggestions.getList()) {
                // 1.7.10 replaces the last word: keep what goes from its start.
                String applied = s.apply(input);
                out.add(applied.substring(Math.min(lastWordStart, applied.length())));
            }
            return out;
        }

        @Override
        public int compareTo(Object o) {
            return o instanceof net.minecraft.command.ICommand c ? name.compareTo(c.getCommandName()) : 0;
        }
    }
}
