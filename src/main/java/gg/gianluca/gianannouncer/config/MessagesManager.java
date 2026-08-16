package gg.gianluca.gianannouncer.config;

import gg.gianluca.gianannouncer.GianAnnouncer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class MessagesManager {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final GianAnnouncer plugin;
    private FileConfiguration config;
    private Component prefix;

    public MessagesManager(GianAnnouncer plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(file);
        prefix = MINI.deserialize(config.getString("prefix", "<gray>[<white>GA</white>] </gray>"));
    }

    public void reload() {
        load();
    }

    private String raw(String key) {
        String value = config.getString(key);
        if (value == null) {
            plugin.getLogger().warning("Missing message key: " + key);
            return "<red>Missing: " + key;
        }
        return value;
    }

    public Component get(String key, TagResolver... resolvers) {
        return resolvers.length == 0
            ? MINI.deserialize(raw(key))
            : MINI.deserialize(raw(key), resolvers);
    }

    public Component getPrefixed(String key, TagResolver... resolvers) {
        return prefix.append(get(key, resolvers));
    }

    public void send(CommandSender sender, String key, TagResolver... resolvers) {
        sender.sendMessage(getPrefixed(key, resolvers));
    }
}
