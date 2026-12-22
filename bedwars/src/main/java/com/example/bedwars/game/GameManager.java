package com.example.bedwars.game;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.ArenaState;
import com.example.bedwars.arena.GeneratorPoint;
import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.arena.TeamData;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GameManager {

    private final BedWarsPlugin plugin;
    private final Map<Arena, ActiveGame> games = new HashMap<>();
    private final NamespacedKey shopTypeKey;

    public GameManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.shopTypeKey = new NamespacedKey(plugin, "bw_shop_type");
    }

    public void join(Player player, Arena arena) {
        if (arena.getState() != ArenaState.WAITING && arena.getState() != ArenaState.STARTING) {
            player.sendMessage(ChatColor.RED + "That arena isn't open right now.");
            return;
        }
        if (getArenaOf(player) != null) {
            player.sendMessage(ChatColor.RED + "You're already in a game. Use /bw leave first.");
            return;
        }
        ActiveGame game = games.computeIfAbsent(arena, ActiveGame::new);
        if (game.waitingPlayers.size() >= arena.getMaxPlayers()) {
            player.sendMessage(ChatColor.RED + "That arena is full.");
            return;
        }

        game.waitingPlayers.add(player.getUniqueId());
        player.teleport(arena.getLobbySpawn());
        player.setGameMode(GameMode.ADVENTURE);
        player.getInventory().clear();
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));

        broadcastToWaiting(arena, ChatColor.YELLOW + player.getName() + " joined ("
                + game.waitingPlayers.size() + "/" + arena.getMaxPlayers() + ")");

        if (game.waitingPlayers.size() >= arena.getMinPlayers() && arena.getState() == ArenaState.WAITING) {
            arena.setState(ArenaState.STARTING);
            CountdownTask countdown = new CountdownTask(this, arena, plugin.getConfig().getInt("lobby-countdown-seconds", 20));
            game.countdownTask = countdown.runTaskTimer(plugin, 0L, 20L);
        }
    }

    public void leave(Player player) {
        Arena arena = getArenaOf(player);
        if (arena == null) {
            player.sendMessage(ChatColor.RED + "You're not in a game.");
            return;
        }
        removeFromGame(player, arena);
        sendToHub(player);
        player.sendMessage(ChatColor.YELLOW + "You left the arena.");
    }

    /** Same bookkeeping as {@link #leave}, but with no messaging/teleport of the leaving player - for disconnects. */
    public void handleQuit(Player player) {
        Arena arena = getArenaOf(player);
        if (arena != null) {
            removeFromGame(player, arena);
        }
    }

    private void removeFromGame(Player player, Arena arena) {
        ActiveGame game = games.get(arena);
        game.waitingPlayers.remove(player.getUniqueId());
        GamePlayer gamePlayer = game.gamePlayers.remove(player.getUniqueId());
        if (gamePlayer != null) {
            TeamData team = arena.getOrCreateTeam(gamePlayer.getTeam());
            team.getMembers().remove(player.getUniqueId());
            gamePlayer.setAlive(false);
        }

        if (arena.getState() == ArenaState.STARTING && game.waitingPlayers.size() < arena.getMinPlayers()) {
            resetCountdown(arena);
        }
        if (arena.getState() == ArenaState.PLAYING) {
            checkWinCondition(arena);
        }
        if (game.waitingPlayers.isEmpty() && game.gamePlayers.isEmpty()) {
            games.remove(arena);
        }
    }

    public void resetCountdown(Arena arena) {
        ActiveGame game = games.get(arena);
        if (game != null && game.countdownTask != null) {
            game.countdownTask.cancel();
            game.countdownTask = null;
        }
        if (arena.getState() == ArenaState.STARTING) {
            arena.setState(ArenaState.WAITING);
        }
    }

    public int countWaiting(Arena arena) {
        ActiveGame game = games.get(arena);
        return game == null ? 0 : game.waitingPlayers.size();
    }

    public java.util.Set<UUID> getWaitingPlayers(Arena arena) {
        ActiveGame game = games.get(arena);
        return game == null ? java.util.Set.of() : game.waitingPlayers;
    }

    public java.util.Set<UUID> getGamePlayers(Arena arena) {
        ActiveGame game = games.get(arena);
        if (game == null) {
            return java.util.Set.of();
        }
        return arena.getState() == ArenaState.PLAYING ? game.gamePlayers.keySet() : game.waitingPlayers;
    }

    public void startGame(Arena arena) {
        ActiveGame game = games.get(arena);
        if (game == null) {
            return;
        }
        arena.setState(ArenaState.PLAYING);

        List<TeamColor> order = new ArrayList<>(arena.getTeams().keySet());
        int teamIndex = 0;
        for (UUID uuid : game.waitingPlayers) {
            TeamData team;
            int attempts = 0;
            do {
                team = arena.getOrCreateTeam(order.get(teamIndex % order.size()));
                teamIndex++;
                attempts++;
            } while (team.getMembers().size() >= arena.getMaxPlayersPerTeam() && attempts <= order.size());

            Player player = org.bukkit.Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }
            GamePlayer gamePlayer = new GamePlayer(uuid, arena, team.getColor());
            game.gamePlayers.put(uuid, gamePlayer);
            team.getMembers().add(uuid);

            player.setGameMode(GameMode.SURVIVAL);
            player.teleport(team.getSpawnPoint());
            plugin.getKitGiver().giveFullKit(player, gamePlayer);
            player.sendMessage(ChatColor.GREEN + "You are on " + team.getColor().coloredName() + ChatColor.GREEN + "!");
        }
        game.waitingPlayers.clear();

        for (GeneratorPoint point : arena.getGenerators()) {
            game.tasks.add(new GeneratorTask(arena, point).runTaskTimer(plugin, 20L, 20L));
        }
        game.tasks.add(new TrapTask(arena).runTaskTimer(plugin, 20L, 20L));
        game.tasks.add(new ScoreboardTask(this, arena).runTaskTimer(plugin, 0L, 20L));

        spawnShopEntities(arena, game);

        broadcastToGame(arena, ChatColor.GREEN + "" + ChatColor.BOLD + "The game has started! Protect your bed!");
    }

    private void spawnShopEntities(Arena arena, ActiveGame game) {
        for (Location loc : arena.getShopPoints()) {
            game.shopEntities.add(spawnShopVillager(loc, "item"));
        }
        for (Location loc : arena.getUpgradeShopPoints()) {
            game.shopEntities.add(spawnShopVillager(loc, "upgrade"));
        }
    }

    private Entity spawnShopVillager(Location location, String type) {
        Villager villager = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER);
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setSilent(true);
        villager.setCollidable(false);
        villager.setCustomName(type.equals("item") ? ChatColor.GREEN + "Item Shop" : ChatColor.AQUA + "Upgrades");
        villager.setCustomNameVisible(true);
        villager.getPersistentDataContainer().set(shopTypeKey, PersistentDataType.STRING, type);
        return villager;
    }

    public void endGame(Arena arena, TeamColor winner) {
        ActiveGame game = games.get(arena);
        if (game == null) {
            return;
        }
        String message = winner != null
                ? ChatColor.GOLD + "" + ChatColor.BOLD + winner.coloredName() + ChatColor.GOLD + " wins the game!"
                : ChatColor.GOLD + "The game has ended.";
        broadcastToGame(arena, message);

        for (UUID uuid : new ArrayList<>(game.gamePlayers.keySet())) {
            Player player = org.bukkit.Bukkit.getPlayer(uuid);
            if (player != null) {
                sendToHub(player);
            }
        }

        game.tasks.forEach(org.bukkit.scheduler.BukkitTask::cancel);
        if (game.countdownTask != null) {
            game.countdownTask.cancel();
        }
        game.shopEntities.forEach(Entity::remove);

        for (TeamData team : arena.getTeams().values()) {
            team.resetForNewGame();
        }
        arena.setState(ArenaState.RESTARTING);
        games.remove(arena);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (arena.getState() == ArenaState.RESTARTING) {
                arena.setState(ArenaState.WAITING);
            }
        }, 100L);
    }

    private void sendToHub(Player player) {
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.setHealth(player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
        player.setFoodLevel(20);
        Location hub = plugin.getHubLocation();
        if (hub != null) {
            player.teleport(hub);
        }
    }

    public void respawnPlayer(GamePlayer gamePlayer) {
        Player player = org.bukkit.Bukkit.getPlayer(gamePlayer.getUuid());
        if (player == null) {
            return;
        }
        TeamData team = gamePlayer.getArena().getOrCreateTeam(gamePlayer.getTeam());
        int delay = plugin.getConfig().getInt("respawn-delay-seconds", 5);
        player.setGameMode(GameMode.SPECTATOR);
        player.teleport(team.getSpawnPoint());
        player.sendMessage(ChatColor.YELLOW + "Respawning in " + delay + " seconds...");

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline() || !gamePlayer.isAlive()) {
                return;
            }
            player.setGameMode(GameMode.SURVIVAL);
            player.teleport(team.getSpawnPoint());
            plugin.getKitGiver().giveFullKit(player, gamePlayer);
        }, delay * 20L);
    }

    public void eliminatePlayer(GamePlayer gamePlayer) {
        gamePlayer.setAlive(false);
        Player player = org.bukkit.Bukkit.getPlayer(gamePlayer.getUuid());
        Arena arena = gamePlayer.getArena();
        if (player != null) {
            player.setGameMode(GameMode.SPECTATOR);
            Location spectatorSpawn = arena.getSpectatorSpawn() != null ? arena.getSpectatorSpawn() : arena.getLobbySpawn();
            player.teleport(spectatorSpawn);
        }
        broadcastToGame(arena, ChatColor.RED + (player != null ? player.getName() : "A player")
                + " has been eliminated!");

        TeamData team = arena.getOrCreateTeam(gamePlayer.getTeam());
        boolean teamAlive = team.getMembers().stream()
                .anyMatch(uuid -> {
                    GamePlayer gp = getGamePlayer(uuid);
                    return gp != null && gp.isAlive();
                });
        if (!teamAlive) {
            broadcastToGame(arena, ChatColor.RED + "" + ChatColor.BOLD + team.getColor().coloredName()
                    + ChatColor.RED + ChatColor.BOLD + " has been eliminated!");
        }
        checkWinCondition(arena);
    }

    public void checkWinCondition(Arena arena) {
        ActiveGame game = games.get(arena);
        if (game == null || arena.getState() != ArenaState.PLAYING) {
            return;
        }
        List<TeamData> remaining = new ArrayList<>();
        for (TeamData team : arena.getTeams().values()) {
            if (team.getMembers().isEmpty()) {
                continue;
            }
            boolean anyAlive = team.getMembers().stream().anyMatch(uuid -> {
                GamePlayer gp = getGamePlayer(uuid);
                return gp != null && gp.isAlive();
            });
            if (anyAlive || !team.isBedDestroyed()) {
                remaining.add(team);
            }
        }
        if (remaining.size() <= 1) {
            endGame(arena, remaining.isEmpty() ? null : remaining.get(0).getColor());
        }
    }

    public String getShopType(Entity entity) {
        if (!entity.getPersistentDataContainer().has(shopTypeKey, PersistentDataType.STRING)) {
            return null;
        }
        return entity.getPersistentDataContainer().get(shopTypeKey, PersistentDataType.STRING);
    }

    public GamePlayer getGamePlayer(UUID uuid) {
        for (ActiveGame game : games.values()) {
            GamePlayer gp = game.gamePlayers.get(uuid);
            if (gp != null) {
                return gp;
            }
        }
        return null;
    }

    public GamePlayer getGamePlayer(Player player) {
        return getGamePlayer(player.getUniqueId());
    }

    public Arena getArenaOf(Player player) {
        for (ActiveGame game : games.values()) {
            if (game.waitingPlayers.contains(player.getUniqueId()) || game.gamePlayers.containsKey(player.getUniqueId())) {
                return game.arena;
            }
        }
        return null;
    }

    public boolean isInGame(Player player) {
        return getArenaOf(player) != null;
    }

    public boolean isWaitingOnly(Player player) {
        Arena arena = getArenaOf(player);
        return arena != null && getGamePlayer(player) == null;
    }

    public void trackPlacedBlock(Arena arena, Location location) {
        ActiveGame game = games.get(arena);
        if (game != null) {
            game.placedBlocks.add(location);
        }
    }

    public boolean untrackPlacedBlock(Arena arena, Location location) {
        ActiveGame game = games.get(arena);
        return game != null && game.placedBlocks.remove(location);
    }

    /** Finds the team whose bed occupies (or is adjacent to) the given block location, in a currently playing arena. */
    public TeamData findBedAt(Location blockLocation) {
        for (ActiveGame game : games.values()) {
            if (game.arena.getState() != ArenaState.PLAYING) {
                continue;
            }
            for (TeamData team : game.arena.getTeams().values()) {
                Location bed = team.getBedLocation();
                if (bed != null && bed.getWorld().equals(blockLocation.getWorld())
                        && bed.distanceSquared(blockLocation) <= 2.0) {
                    return team;
                }
            }
        }
        return null;
    }

    private void broadcastToWaiting(Arena arena, String message) {
        for (UUID uuid : getWaitingPlayers(arena)) {
            Player player = org.bukkit.Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }

    private void broadcastToGame(Arena arena, String message) {
        ActiveGame game = games.get(arena);
        if (game == null) {
            return;
        }
        for (UUID uuid : game.gamePlayers.keySet()) {
            Player player = org.bukkit.Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }
}
