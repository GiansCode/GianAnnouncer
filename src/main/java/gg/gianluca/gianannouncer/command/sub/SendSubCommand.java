package gg.gianluca.gianannouncer.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import gg.gianluca.gianannouncer.GianAnnouncer;
import gg.gianluca.gianannouncer.announcement.Announcement;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class SendSubCommand {

    private final GianAnnouncer plugin;

    public SendSubCommand(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("send")
            .requires(src -> src.getSender().hasPermission("gianannouncer.send"))
            .then(Commands.argument("player", ArgumentTypes.players())
                .then(Commands.argument("announcement", StringArgumentType.word())
                    .suggests((ctx, builder) -> {
                        String input = builder.getRemaining().toLowerCase();
                        plugin.getAnnouncementManager().getKeys().stream()
                            .filter(k -> k.toLowerCase().startsWith(input))
                            .forEach(builder::suggest);
                        return builder.buildFuture();
                    })
                    .executes(ctx -> {
                        CommandSender sender = ctx.getSource().getSender();
                        String announcementKey = StringArgumentType.getString(ctx, "announcement");

                        Announcement announcement = plugin.getAnnouncementManager().get(announcementKey);
                        if (announcement == null) {
                            plugin.getMessagesManager().send(sender, "commands.send.not-found",
                                Placeholder.unparsed("key", announcementKey));
                            return Command.SINGLE_SUCCESS;
                        }

                        List<Player> targets = ctx.getArgument("player", PlayerSelectorArgumentResolver.class)
                            .resolve(ctx.getSource());

                        for (Player target : targets) {
                            plugin.getAnnouncementScheduler().sendTo(target, announcement);
                        }

                        plugin.getMessagesManager().send(sender, "commands.send.success",
                            Placeholder.unparsed("announcement", announcementKey),
                            Placeholder.unparsed("count", String.valueOf(targets.size())));

                        return Command.SINGLE_SUCCESS;
                    })
                )
            )
            .build();
    }
}
