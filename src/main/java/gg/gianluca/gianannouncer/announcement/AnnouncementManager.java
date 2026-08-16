package gg.gianluca.gianannouncer.announcement;

import gg.gianluca.gianannouncer.GianAnnouncer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class AnnouncementManager {

    private final GianAnnouncer plugin;
    private final Map<String, Announcement> announcements = new LinkedHashMap<>();
    private List<String> orderedKeys = new ArrayList<>();
    private int sequentialIndex = 0;

    public AnnouncementManager(GianAnnouncer plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        announcements.clear();

        File file = new File(plugin.getDataFolder(), "announcements.yml");
        if (!file.exists()) {
            plugin.saveResource("announcements.yml", false);
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = config.getConfigurationSection("announcements");
        if (root == null) return;

        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) continue;

            List<String> lines = section.getStringList("lines");
            boolean soundEnabled = section.getBoolean("sound.enabled", false);
            String soundName = section.getString("sound.sound", "ENTITY_PLAYER_LEVELUP");
            float volume = (float) section.getDouble("sound.volume", 1.0);
            float pitch = (float) section.getDouble("sound.pitch", 1.0);

            announcements.put(key, new Announcement(key, lines, soundEnabled, soundName, volume, pitch));
        }

        orderedKeys = new ArrayList<>(announcements.keySet());
        sequentialIndex = 0;
    }

    public void reload() {
        load();
    }

    public Announcement getNext() {
        if (orderedKeys.isEmpty()) return null;

        if (plugin.getConfigManager().isRandomOrder()) {
            return announcements.get(orderedKeys.get(ThreadLocalRandom.current().nextInt(orderedKeys.size())));
        }

        String key = orderedKeys.get(sequentialIndex);
        sequentialIndex = (sequentialIndex + 1) % orderedKeys.size();
        return announcements.get(key);
    }

    public Announcement get(String key) {
        return announcements.get(key);
    }

    public Map<String, Announcement> getAll() {
        return Collections.unmodifiableMap(announcements);
    }

    public Set<String> getKeys() {
        return Collections.unmodifiableSet(announcements.keySet());
    }

    public int count() {
        return announcements.size();
    }
}
