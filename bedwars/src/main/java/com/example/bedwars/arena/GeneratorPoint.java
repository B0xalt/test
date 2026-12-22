package com.example.bedwars.arena;

import org.bukkit.Location;

/**
 * A resource spawn point placed in the world. {@code team} is set for a
 * team's own iron/gold generator (so its spawn rate follows that team's
 * forge upgrade) and left null for a neutral diamond/emerald generator.
 */
public class GeneratorPoint {

    private final GeneratorType type;
    private final Location location;
    private final TeamColor team;

    public GeneratorPoint(GeneratorType type, Location location, TeamColor team) {
        this.type = type;
        this.location = location;
        this.team = team;
    }

    public GeneratorType getType() {
        return type;
    }

    public Location getLocation() {
        return location;
    }

    public TeamColor getTeam() {
        return team;
    }
}
