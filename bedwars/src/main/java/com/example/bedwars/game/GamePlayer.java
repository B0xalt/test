package com.example.bedwars.game;

import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamColor;

import java.util.UUID;

public class GamePlayer {

    private final UUID uuid;
    private final Arena arena;
    private final TeamColor team;
    private boolean alive = true;
    private int kills = 0;
    private int finalKills = 0;

    private int pickaxeTier = 0;
    private int axeTier = 0;
    private boolean shearsBought = false;
    private int armorTier = 0;

    public GamePlayer(UUID uuid, Arena arena, TeamColor team) {
        this.uuid = uuid;
        this.arena = arena;
        this.team = team;
    }

    public UUID getUuid() {
        return uuid;
    }

    public Arena getArena() {
        return arena;
    }

    public TeamColor getTeam() {
        return team;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public int getKills() {
        return kills;
    }

    public void addKill() {
        kills++;
    }

    public int getFinalKills() {
        return finalKills;
    }

    public void addFinalKill() {
        finalKills++;
    }

    public int getPickaxeTier() {
        return pickaxeTier;
    }

    public void setPickaxeTier(int pickaxeTier) {
        this.pickaxeTier = pickaxeTier;
    }

    public int getAxeTier() {
        return axeTier;
    }

    public void setAxeTier(int axeTier) {
        this.axeTier = axeTier;
    }

    public boolean isShearsBought() {
        return shearsBought;
    }

    public void setShearsBought(boolean shearsBought) {
        this.shearsBought = shearsBought;
    }

    public int getArmorTier() {
        return armorTier;
    }

    public void setArmorTier(int armorTier) {
        this.armorTier = armorTier;
    }
}
