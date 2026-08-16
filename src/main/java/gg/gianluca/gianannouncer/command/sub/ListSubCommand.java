package gg.gianluca.gianannouncer.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.gianluca.gianannouncer.GianAnnouncer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

import java.util.Map;

@SuppressWarnings("UnstableApiUsage")
public class ListSubCommand {

    private final GianAnnouncer plugin;

    public ListSubCommand(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("list")
            .requires(src -> src.getSender().hasPermission("gianannouncer.list"))
            .executes(ctx -> {
                CommandSender sender = ctx.getSource().getSender();
                Map<String, ?> all = plugin.getAnnouncementManager().getAll();

                if (all.isEmpty()) {
                    plugin.getMessagesManager().send(sender, "commands.list.empty");
                    return Command.SINGLE_SUCCESS;
                }

                plugin.getMessagesManager().send(sender, "commands.list.header",
                    Placeholder.unparsed("count", String.valueOf(all.size())));

                for (String key : all.keySet()) {
                    plugin.getMessagesManager().send(sender, "commands.list.entry",
                        Placeholder.unparsed("key", key));
                }

                return Command.SINGLE_SUCCESS;
            })
            .build();
    }
}
