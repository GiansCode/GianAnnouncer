package gg.gianluca.gianannouncer.command;

import com.mojang.brigadier.Command;
import gg.gianluca.gianannouncer.GianAnnouncer;
import gg.gianluca.gianannouncer.command.sub.ListSubCommand;
import gg.gianluca.gianannouncer.command.sub.ReloadSubCommand;
import gg.gianluca.gianannouncer.command.sub.SendSubCommand;
import gg.gianluca.gianannouncer.command.sub.ToggleSubCommand;
import io.papermc.paper.command.brigadier.Commands;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class GianAnnouncerCommand {

    private final GianAnnouncer plugin;

    public GianAnnouncerCommand(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    public void register(Commands commands) {
        commands.register(
            Commands.literal("gianannouncer")
                .requires(src -> src.getSender().hasPermission("gianannouncer.use"))
                .then(new ListSubCommand(plugin).build())
                .then(new SendSubCommand(plugin).build())
                .then(new ReloadSubCommand(plugin).build())
                .then(new ToggleSubCommand(plugin).build())
                .executes(ctx -> {
                    plugin.getMessagesManager().send(ctx.getSource().getSender(), "commands.usage");
                    return Command.SINGLE_SUCCESS;
                })
                .build(),
            "GianAnnouncer plugin command",
            List.of("ga", "announcer")
        );
    }
}
