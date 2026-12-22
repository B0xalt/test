package com.example.bedwars.arena;

import com.example.bedwars.shop.TeamUpgrades;
import org.bukkit.Location;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class TeamData {

    private final TeamColor color;
    private Location spawnPoint;
    private Location bedLocation;
    private final Set<UUID> members = new LinkedHashSet<>();
    private boolean bedDestroyed;
    private final TeamUpgrades upgrades = new TeamUpgrades();

    public TeamData(TeamColor color) {
        this.color = color;
    }

    public TeamColor getColor() {
        return color;
    }

    public Location getSpawnPoint() {
        return spawnPoint;
    }

    public void setSpawnPoint(Location spawnPoint) {
        this.spawnPoint = spawnPoint;
    }

    public Location getBedLocation() {
        return bedLocation;
    }

    public void setBedLocation(Location bedLocation) {
        this.bedLocation = bedLocation;
    }

    public Set<UUID> getMembers() {
        return members;
    }

    public boolean isBedDestroyed() {
        return bedDestroyed;
    }

    public void setBedDestroyed(boolean bedDestroyed) {
        this.bedDestroyed = bedDestroyed;
    }

    public TeamUpgrades getUpgrades() {
        return upgrades;
    }

    public boolean isFullySetUp() {
        return spawnPoint != null && bedLocation != null;
    }

    public void resetForNewGame() {
        members.clear();
        bedDestroyed = false;
        upgrades.reset();
    }
}
