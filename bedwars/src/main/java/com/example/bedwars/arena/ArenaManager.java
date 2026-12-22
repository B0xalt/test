package com.example.bedwars.arena;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ArenaManager {

    private final BedWarsPlugin plugin;
    private final Map<String, Arena> arenas = new LinkedHashMap<>();
    private final File file;

    public ArenaManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "arenas.yml");
        load();
    }

    public Arena create(String name) {
        Arena arena = new Arena(name);
        arenas.put(name.toLowerCase(java.util.Locale.ROOT), arena);
        save();
        return arena;
    }

    public void delete(String name) {
        arenas.remove(name.toLowerCase(java.util.Locale.ROOT));
        save();
    }

    public Arena get(String name) {
        return arenas.get(name.toLowerCase(java.util.Locale.ROOT));
    }

    public Map<String, Arena> getArenas() {
        return arenas;
    }

    public void load() {
        arenas.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection arenasSection = config.getConfigurationSection("arenas");
        if (arenasSection == null) {
            return;
        }
        for (String key : arenasSection.getKeys(false)) {
            ConfigurationSection s = arenasSection.getConfigurationSection(key);
            if (s == null) {
                continue;
            }
            Arena arena = new Arena(s.getString("name", key));
            arena.setLobbySpawn(LocationUtil.read(s, "lobby"));
            arena.setSpectatorSpawn(LocationUtil.read(s, "spectator"));
            arena.setMinPlayers(s.getInt("min-players", 4));
            arena.setMaxPlayersPerTeam(s.getInt("max-players-per-team", 2));

            ConfigurationSection teamsSection = s.getConfigurationSection("teams");
            if (teamsSection != null) {
                for (String teamKey : teamsSection.getKeys(false)) {
                    TeamColor color = safeTeamColor(teamKey);
                    if (color == null) {
                        continue;
                    }
                    ConfigurationSection teamSection = teamsSection.getConfigurationSection(teamKey);
                    TeamData team = arena.getOrCreateTeam(color);
                    team.setSpawnPoint(LocationUtil.read(teamSection, "spawn"));
                    team.setBedLocation(LocationUtil.read(teamSection, "bed"));
                }
            }

            java.util.List<Map<?, ?>> generatorMaps = s.getMapList("generators");
            for (Map<?, ?> map : generatorMaps) {
                GeneratorType type = safeGeneratorType(String.valueOf(map.get("type")));
                Location loc = readInlineLocation(map);
                if (type == null || loc == null) {
                    continue;
                }
                TeamColor team = safeTeamColor(String.valueOf(map.get("team")));
                arena.getGenerators().add(new GeneratorPoint(type, loc, team));
            }

            readLocationList(s, "shops", arena.getShopPoints());
            readLocationList(s, "upgrade-shops", arena.getUpgradeShopPoints());

            arena.setState(arena.isReadyToLeaveSetup() ? ArenaState.WAITING : ArenaState.SETUP);
            arenas.put(arena.getName().toLowerCase(java.util.Locale.ROOT), arena);
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        ConfigurationSection arenasSection = config.createSection("arenas");
        for (Arena arena : arenas.values()) {
            ConfigurationSection s = arenasSection.createSection(arena.getName());
            s.set("name", arena.getName());
            LocationUtil.write(s, "lobby", arena.getLobbySpawn());
            LocationUtil.write(s, "spectator", arena.getSpectatorSpawn());
            s.set("min-players", arena.getMinPlayers());
            s.set("max-players-per-team", arena.getMaxPlayersPerTeam());

            ConfigurationSection teamsSection = s.createSection("teams");
            for (TeamData team : arena.getTeams().values()) {
                ConfigurationSection teamSection = teamsSection.createSection(team.getColor().name());
                LocationUtil.write(teamSection, "spawn", team.getSpawnPoint());
                LocationUtil.write(teamSection, "bed", team.getBedLocation());
            }

            java.util.List<Map<String, Object>> generatorMaps = new java.util.ArrayList<>();
            for (GeneratorPoint point : arena.getGenerators()) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("type", point.getType().name());
                map.put("team", point.getTeam() == null ? null : point.getTeam().name());
                putInlineLocation(map, point.getLocation());
                generatorMaps.add(map);
            }
            s.set("generators", generatorMaps);

            writeLocationList(s, "shops", arena.getShopPoints());
            writeLocationList(s, "upgrade-shops", arena.getUpgradeShopPoints());
        }
        try {
            plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save arenas.yml: " + e.getMessage());
        }
    }

    private void readLocationList(ConfigurationSection s, String path, java.util.List<Location> target) {
        java.util.List<Map<?, ?>> maps = s.getMapList(path);
        for (Map<?, ?> map : maps) {
            Location loc = readInlineLocation(map);
            if (loc != null) {
                target.add(loc);
            }
        }
    }

    private void writeLocationList(ConfigurationSection s, String path, java.util.List<Location> locations) {
        java.util.List<Map<String, Object>> maps = new java.util.ArrayList<>();
        for (Location loc : locations) {
            Map<String, Object> map = new LinkedHashMap<>();
            putInlineLocation(map, loc);
            maps.add(map);
        }
        s.set(path, maps);
    }

    private void putInlineLocation(Map<String, Object> map, Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        map.put("world", location.getWorld().getName());
        map.put("x", location.getX());
        map.put("y", location.getY());
        map.put("z", location.getZ());
        map.put("yaw", (double) location.getYaw());
        map.put("pitch", (double) location.getPitch());
    }

    private Location readInlineLocation(Map<?, ?> map) {
        Object worldNameObj = map.get("world");
        if (!(worldNameObj instanceof String worldName)) {
            return null;
        }
        org.bukkit.World world = org.bukkit.Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, asDouble(map.get("x")), asDouble(map.get("y")), asDouble(map.get("z")),
                (float) asDouble(map.get("yaw")), (float) asDouble(map.get("pitch")));
    }

    private double asDouble(Object o) {
        return o instanceof Number number ? number.doubleValue() : 0.0;
    }

    private TeamColor safeTeamColor(String name) {
        try {
            return TeamColor.valueOf(name.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    private GeneratorType safeGeneratorType(String name) {
        try {
            return GeneratorType.valueOf(name.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }
}
