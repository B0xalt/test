package com.example.bedwars.game;

import com.example.bedwars.arena.Arena;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Per-arena run state. One arena hosts one game at a time.
 */
class ActiveGame {

    final Arena arena;
    final Set<UUID> waitingPlayers = new LinkedHashSet<>();
    final Map<UUID, GamePlayer> gamePlayers = new HashMap<>();
    final List<Entity> shopEntities = new ArrayList<>();
    final List<BukkitTask> tasks = new ArrayList<>();
    final Set<org.bukkit.Location> placedBlocks = new java.util.HashSet<>();
    BukkitTask countdownTask;

    ActiveGame(Arena arena) {
        this.arena = arena;
    }
}
