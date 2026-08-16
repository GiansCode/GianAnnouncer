package gg.gianluca.gianannouncer.scheduler;

import gg.gianluca.gianannouncer.GianAnnouncer;
import gg.gianluca.gianannouncer.announcement.Announcement;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;

public class AnnouncementScheduler {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final GianAnnouncer plugin;
    private ScheduledTask task;

    public AnnouncementScheduler(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    public void start() {
        long intervalTicks = Math.max(1L, (long) plugin.getConfigManager().getMessageInterval() * 20L);
        task = plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(
            plugin,
            scheduledTask -> broadcast(),
            intervalTicks,
            intervalTicks
        );
    }

    public void stop() {
        if (task != null && !task.isCancelled()) {
            task.cancel();
            task = null;
        }
    }

    public void restart() {
        stop();
        start();
    }

    private void broadcast() {
        Announcement announcement = plugin.getAnnouncementManager().getNext();
        if (announcement == null) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!plugin.getPlayerDataManager().isEnabled(player.getUniqueId())) continue;
            player.getScheduler().run(plugin, scheduledTask -> {
                if (!player.isOnline()) return;

                List<String> enabledWorlds = plugin.getConfigManager().getEnabledWorlds();
                if (!enabledWorlds.isEmpty() && !enabledWorlds.contains(player.getWorld().getName())) {
                    return;
                }

                deliver(player, announcement);
            }, null);
        }
    }

    /**
     * Delivers an announcement on the player's owning region so Folia thread rules are respected.
     */
    public void sendTo(Player player, Announcement announcement) {
        player.getScheduler().run(plugin, scheduledTask -> deliver(player, announcement), null);
    }

    private void deliver(Player player, Announcement announcement) {
        if (!player.isOnline()) return;

        for (String line : announcement.lines()) {
            String parsed = plugin.isPapiEnabled()
                ? me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, line)
                : line;
            player.sendMessage(MINI.deserialize(parsed));
        }

        if (announcement.soundEnabled()) {
            playSound(player, announcement);
        }
    }

    private void playSound(Player player, Announcement announcement) {
        String raw = announcement.soundName().toLowerCase();
        NamespacedKey key = raw.contains(":") ? NamespacedKey.fromString(raw) : NamespacedKey.minecraft(raw);
        if (key == null) return;
        Sound sound = Registry.SOUNDS.get(key);
        if (sound == null) return;
        player.playSound(player.getLocation(), sound, announcement.volume(), announcement.pitch());
    }
}
