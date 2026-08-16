package gg.gianluca.gianannouncer.config;

import gg.gianluca.gianannouncer.GianAnnouncer;

import java.util.List;

public class ConfigManager {

    private final GianAnnouncer plugin;

    private int messageInterval;
    private boolean randomOrder;
    private List<String> enabledWorlds;

    public ConfigManager(GianAnnouncer plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        messageInterval = plugin.getConfig().getInt("message-interval", 300);
        randomOrder = plugin.getConfig().getBoolean("send-in-random-order", true);
        enabledWorlds = List.copyOf(plugin.getConfig().getStringList("enabled-worlds"));
    }

    public void reload() {
        load();
    }

    public int getMessageInterval() { return messageInterval; }
    public boolean isRandomOrder() { return randomOrder; }
    public List<String> getEnabledWorlds() { return enabledWorlds; }
}
