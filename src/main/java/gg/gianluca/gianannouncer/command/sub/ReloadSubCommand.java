package gg.gianluca.gianannouncer.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.gianluca.gianannouncer.GianAnnouncer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

@SuppressWarnings("UnstableApiUsage")
public class ReloadSubCommand {

    private final GianAnnouncer plugin;

    public ReloadSubCommand(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("reload")
            .requires(src -> src.getSender().hasPermission("gianannouncer.reload"))
            .executes(ctx -> {
                var sender = ctx.getSource().getSender();
                plugin.getServer().getGlobalRegionScheduler().execute(plugin, () -> {
                    plugin.reload();
                    plugin.getMessagesManager().send(sender, "commands.reload.success");
                });
                return Command.SINGLE_SUCCESS;
            })
            .build();
    }
}
