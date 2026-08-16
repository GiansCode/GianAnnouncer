package gg.gianluca.gianannouncer.announcement;

import java.util.List;

public record Announcement(
    String key,
    List<String> lines,
    boolean soundEnabled,
    String soundName,
    float volume,
    float pitch
) {}
