# BukkitDemo

A minimal Spigot/Bukkit plugin used to get familiar with the core pieces of
the Bukkit API. Builds with Maven against `spigot-api` (provided scope —
the actual implementation is supplied by the server at runtime).

## What it covers

- **Plugin lifecycle** — `JavaPlugin.onEnable()` / `onDisable()`
  (`BukkitDemoPlugin`).
- **Events** — implementing `Listener`, handling `PlayerJoinEvent` with
  `@EventHandler`, and registering it via
  `getServer().getPluginManager().registerEvents(...)`
  (`listeners/PlayerJoinListener`).
- **Commands** — `CommandExecutor`, reading `plugin.yml`-declared commands,
  and permission checks via `Player#hasPermission`
  (`commands/GreetCommand`, `commands/WarpCommand`).
- **Persistent config** — `saveDefaultConfig()`, `getConfig()`, and storing
  `Location` objects in `config.yml` (`WarpManager`).
- **plugin.yml** — declares the plugin's main class, commands, and a custom
  permission node.

## Build

```
mvn package
```

The resulting jar is at `target/bukkit-demo.jar`. Drop it into a Spigot/Paper
server's `plugins/` folder and restart the server to load it.

## Try it in-game

- `/greet [name]` — sends a greeting.
- `/setwarp <name>` — saves your current location (requires
  `bukkitdemo.warp.set`, default: op).
- `/warp <name>` — teleports you to a saved warp.

## Where to go next

- Bukkit/Spigot Javadocs: https://hub.spigotmc.org/javadocs/spigot/
- Full event list: `org.bukkit.event.*` packages in the Javadocs.
- Paper adds extra API on top of Spigot/Bukkit if you need more (async
  chunk loading, adventure text components, etc.) — see paper-api.
