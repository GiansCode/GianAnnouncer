package gg.gianluca.gianannouncer.player;

import gg.gianluca.gianannouncer.GianAnnouncer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {

    private static final String DATA_FILE = "playerdata.yml";
    private static final String DISABLED_KEY = "disabled";

    private final GianAnnouncer plugin;
    private final File file;
    private final Set<UUID> disabledPlayers = ConcurrentHashMap.newKeySet();
    private final Object saveLock = new Object();

    public PlayerDataManager(GianAnnouncer plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), DATA_FILE);
        load();
    }

    private void load() {
        disabledPlayers.clear();
        FileConfiguration data = YamlConfiguration.loadConfiguration(file);
        for (String raw : data.getStringList(DISABLED_KEY)) {
            try {
                disabledPlayers.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void saveAsync() {
        plugin.getServer().getAsyncScheduler().runNow(plugin, scheduledTask -> saveToDisk());
    }

    public void save() {
        saveToDisk();
    }

    private void saveToDisk() {
        synchronized (saveLock) {
            FileConfiguration data = new YamlConfiguration();
            data.set(DISABLED_KEY, disabledPlayers.stream().map(UUID::toString).toList());
            try {
                data.save(file);
            } catch (IOException e) {
                plugin.getLogger().severe("Could not save player data: " + e.getMessage());
            }
        }
    }

    /**
     * @return true if announcements are enabled for this player
     */
    public boolean isEnabled(UUID uuid) {
        return !disabledPlayers.contains(uuid);
    }

    /**
     * Toggles announcement visibility for the given player.
     *
     * @return true if announcements are now enabled, false if now disabled
     */
    public boolean toggle(UUID uuid) {
        boolean wasDisabled = disabledPlayers.remove(uuid);
        if (!wasDisabled) {
            disabledPlayers.add(uuid);
        }
        saveAsync();
        return wasDisabled;
    }
}
