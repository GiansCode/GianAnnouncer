package gg.gianluca.gianannouncer;

import gg.gianluca.gianannouncer.announcement.AnnouncementManager;
import gg.gianluca.gianannouncer.command.GianAnnouncerCommand;
import gg.gianluca.gianannouncer.config.ConfigManager;
import gg.gianluca.gianannouncer.config.MessagesManager;
import gg.gianluca.gianannouncer.expansion.GianAnnouncerExpansion;
import gg.gianluca.gianannouncer.player.PlayerDataManager;
import gg.gianluca.gianannouncer.scheduler.AnnouncementScheduler;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

@SuppressWarnings("UnstableApiUsage")
public final class GianAnnouncer extends JavaPlugin {

    private static GianAnnouncer instance;

    private ConfigManager configManager;
    private MessagesManager messagesManager;
    private AnnouncementManager announcementManager;
    private PlayerDataManager playerDataManager;
    private AnnouncementScheduler scheduler;
    private boolean papiEnabled;

    @Override
    public void onEnable() {
        instance = this;

        configManager = new ConfigManager(this);
        messagesManager = new MessagesManager(this);
        announcementManager = new AnnouncementManager(this);
        playerDataManager = new PlayerDataManager(this);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
            new GianAnnouncerCommand(this).register(event.registrar())
        );

        scheduler = new AnnouncementScheduler(this);
        scheduler.start();

        papiEnabled = getServer().getPluginManager().getPlugin("PlaceholderAPI") != null;
        if (papiEnabled) {
            new GianAnnouncerExpansion(this).register();
        }

        getLogger().info("GianAnnouncer enabled with " + announcementManager.count() + " announcement(s).");
    }

    @Override
    public void onDisable() {
        if (scheduler != null) scheduler.stop();
        if (playerDataManager != null) playerDataManager.save();
    }

    public void reload() {
        configManager.reload();
        messagesManager.reload();
        announcementManager.reload();
        scheduler.restart();
    }

    public static GianAnnouncer getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public MessagesManager getMessagesManager() { return messagesManager; }
    public AnnouncementManager getAnnouncementManager() { return announcementManager; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public AnnouncementScheduler getAnnouncementScheduler() { return scheduler; }
    public boolean isPapiEnabled() { return papiEnabled; }
}
