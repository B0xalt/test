package com.example.bukkitdemo;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class WarpManager {

    private final BukkitDemoPlugin plugin;
    private final Map<String, Location> warps = new HashMap<>();

    public WarpManager(BukkitDemoPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void setWarp(String name, Location location) {
        warps.put(name.toLowerCase(), location);
    }

    public Optional<Location> getWarp(String name) {
        return Optional.ofNullable(warps.get(name.toLowerCase()));
    }

    private void load() {
        FileConfiguration config = plugin.getConfig();
        ConfigurationSection section = config.getConfigurationSection("warps");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            Location location = section.getLocation(key);
            if (location != null) {
                warps.put(key, location);
            }
        }
    }

    public void save() {
        FileConfiguration config = plugin.getConfig();
        config.set("warps", null);
        for (Map.Entry<String, Location> entry : warps.entrySet()) {
            config.set("warps." + entry.getKey(), entry.getValue());
        }
        plugin.saveConfig();
    }
}
