package com.example.bedwars.arena;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Arena {

    private final String name;
    private ArenaState state = ArenaState.SETUP;
    private Location lobbySpawn;
    private Location spectatorSpawn;
    private int minPlayers = 4;
    private int maxPlayersPerTeam = 2;
    private final Map<TeamColor, TeamData> teams = new EnumMap<>(TeamColor.class);
    private final List<GeneratorPoint> generators = new ArrayList<>();
    private final List<Location> shopPoints = new ArrayList<>();
    private final List<Location> upgradeShopPoints = new ArrayList<>();

    public Arena(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public ArenaState getState() {
        return state;
    }

    public void setState(ArenaState state) {
        this.state = state;
    }

    public Location getLobbySpawn() {
        return lobbySpawn;
    }

    public void setLobbySpawn(Location lobbySpawn) {
        this.lobbySpawn = lobbySpawn;
    }

    public Location getSpectatorSpawn() {
        return spectatorSpawn;
    }

    public void setSpectatorSpawn(Location spectatorSpawn) {
        this.spectatorSpawn = spectatorSpawn;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public void setMinPlayers(int minPlayers) {
        this.minPlayers = Math.max(2, minPlayers);
    }

    public int getMaxPlayersPerTeam() {
        return maxPlayersPerTeam;
    }

    public void setMaxPlayersPerTeam(int maxPlayersPerTeam) {
        this.maxPlayersPerTeam = Math.max(1, maxPlayersPerTeam);
    }

    public int getMaxPlayers() {
        return teams.size() * maxPlayersPerTeam;
    }

    public Map<TeamColor, TeamData> getTeams() {
        return teams;
    }

    public TeamData getOrCreateTeam(TeamColor color) {
        return teams.computeIfAbsent(color, TeamData::new);
    }

    public void removeTeam(TeamColor color) {
        teams.remove(color);
    }

    public List<GeneratorPoint> getGenerators() {
        return generators;
    }

    public List<Location> getShopPoints() {
        return shopPoints;
    }

    public List<Location> getUpgradeShopPoints() {
        return upgradeShopPoints;
    }

    public TeamData findTeamOf(java.util.UUID playerId) {
        for (TeamData team : teams.values()) {
            if (team.getMembers().contains(playerId)) {
                return team;
            }
        }
        return null;
    }

    /**
     * An arena is playable once every configured team has both a spawn
     * point and a bed, there are at least two teams, and the lobby spawn
     * is set.
     */
    public boolean isReadyToLeaveSetup() {
        if (lobbySpawn == null || teams.size() < 2) {
            return false;
        }
        for (TeamData team : teams.values()) {
            if (!team.isFullySetUp()) {
                return false;
            }
        }
        return true;
    }
}
