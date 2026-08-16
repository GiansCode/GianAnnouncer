package gg.gianluca.gianannouncer.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.gianluca.gianannouncer.GianAnnouncer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class ToggleSubCommand {

    private final GianAnnouncer plugin;

    public ToggleSubCommand(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("toggle")
            .requires(src -> src.getSender().hasPermission("gianannouncer.toggle"))
            .executes(ctx -> {
                CommandSender sender = ctx.getSource().getSender();
                if (!(sender instanceof Player player)) {
                    plugin.getMessagesManager().send(sender, "general.player-only");
                    return Command.SINGLE_SUCCESS;
                }
                applySelf(player);
                return Command.SINGLE_SUCCESS;
            })
            .then(Commands.argument("player", ArgumentTypes.players())
                .requires(src -> src.getSender().hasPermission("gianannouncer.toggle.others"))
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    List<Player> targets = ctx.getArgument("player", PlayerSelectorArgumentResolver.class)
                        .resolve(ctx.getSource());
                    for (Player target : targets) {
                        applyOther(sender, target);
                    }
                    return Command.SINGLE_SUCCESS;
                })
            )
            .build();
    }

    private void applySelf(Player player) {
        boolean nowEnabled = plugin.getPlayerDataManager().toggle(player.getUniqueId());
        String key = nowEnabled ? "commands.toggle.enabled" : "commands.toggle.disabled";
        plugin.getMessagesManager().send(player, key);
    }

    private void applyOther(CommandSender sender, Player target) {
        boolean nowEnabled = plugin.getPlayerDataManager().toggle(target.getUniqueId());
        String senderKey = nowEnabled ? "commands.toggle.enabled-other-sender" : "commands.toggle.disabled-other-sender";
        String targetKey = nowEnabled ? "commands.toggle.enabled-other-target" : "commands.toggle.disabled-other-target";

        plugin.getMessagesManager().send(sender, senderKey,
            Placeholder.unparsed("player", target.getName()));
        plugin.getMessagesManager().send(target, targetKey);
    }
}
