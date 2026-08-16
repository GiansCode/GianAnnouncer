package gg.gianluca.gianannouncer.expansion;

import gg.gianluca.gianannouncer.GianAnnouncer;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Provides %gianannouncer_<placeholder>% placeholders for PlaceholderAPI.
 *
 * Available placeholders:
 *   %gianannouncer_announcements_count%  - total number of configured announcements
 *   %gianannouncer_toggle%               - "enabled" or "disabled" for the given player
 */
public class GianAnnouncerExpansion extends PlaceholderExpansion {

    private final GianAnnouncer plugin;

    public GianAnnouncerExpansion(GianAnnouncer plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "gianannouncer";
    }

    @Override
    public @NotNull String getAuthor() {
        return String.join(", ", plugin.getPluginMeta().getAuthors());
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        return switch (params) {
            case "announcements_count" ->
                String.valueOf(plugin.getAnnouncementManager().count());
            case "toggle" -> {
                if (player == null || player.getUniqueId() == null) yield "unknown";
                yield plugin.getPlayerDataManager().isEnabled(player.getUniqueId()) ? "enabled" : "disabled";
            }
            default -> null;
        };
    }
}
