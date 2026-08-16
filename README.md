# GianAnnouncer

A performant Paper/Folia announcer plugin. Broadcasts scheduled MiniMessage announcements with optional sounds, PlaceholderAPI support, and per-player toggles.

## Requirements

- Paper or Folia 1.21+
- Java 21
- PlaceholderAPI (optional)

## Commands

| Command | Description |
| --- | --- |
| `/gianannouncer list` | List configured announcements |
| `/gianannouncer send <player> <announcement>` | Send an announcement to selected players |
| `/gianannouncer reload` | Reload configuration |
| `/gianannouncer toggle [player]` | Toggle announcements for yourself or another player |

Aliases: `/ga`, `/announcer`

## Build

```bash
mvn clean package
```

The JAR is written to `target/gianannouncer-1.0.0.jar`.
