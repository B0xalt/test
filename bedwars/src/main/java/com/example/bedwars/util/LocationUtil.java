package com.example.bedwars.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public final class LocationUtil {

    private LocationUtil() {
    }

    public static void write(ConfigurationSection section, String path, Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        ConfigurationSection s = section.createSection(path);
        s.set("world", location.getWorld().getName());
        s.set("x", location.getX());
        s.set("y", location.getY());
        s.set("z", location.getZ());
        s.set("yaw", location.getYaw());
        s.set("pitch", location.getPitch());
    }

    /**
     * Reads a Location written by {@link #write}, or null if the path is
     * missing OR the world it names isn't currently loaded - never a
     * Location with a null World, which would NPE on teleport.
     */
    public static Location read(ConfigurationSection section, String path) {
        ConfigurationSection s = section.getConfigurationSection(path);
        if (s == null) {
            return null;
        }
        String worldName = s.getString("world");
        World world = worldName == null ? null : Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                (float) s.getDouble("yaw"), (float) s.getDouble("pitch"));
    }
}
