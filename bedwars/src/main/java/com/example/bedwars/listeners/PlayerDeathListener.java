package com.example.bedwars.listeners;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.game.GamePlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerDeathListener implements Listener {

    private final BedWarsPlugin plugin;

    public PlayerDeathListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player);
        if (gamePlayer == null) {
            return;
        }

        Arena arena = gamePlayer.getArena();
        TeamData team = arena.getOrCreateTeam(gamePlayer.getTeam());
        boolean willBeEliminated = team.isBedDestroyed();

        Player killer = player.getKiller();
        if (killer != null) {
            GamePlayer killerGp = plugin.getGameManager().getGamePlayer(killer);
            if (killerGp != null) {
                if (willBeEliminated) {
                    killerGp.addFinalKill();
                } else {
                    killerGp.addKill();
                }
            }
        }

        event.setDeathMessage(null);
        event.getDrops().clear();
        event.setDroppedExp(0);

        String cause = willBeEliminated ? "FINAL KILL" : "killed";
        String line = killer != null
                ? ChatColor.GRAY + player.getName() + " was " + cause + " by " + killer.getName()
                : ChatColor.GRAY + player.getName() + " died";
        for (var member : plugin.getGameManager().getGamePlayers(arena)) {
            Player recipient = plugin.getServer().getPlayer(member);
            if (recipient != null) {
                recipient.sendMessage(line);
            }
        }

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && player.isDead()) {
                player.spigot().respawn();
            }
            if (willBeEliminated) {
                plugin.getGameManager().eliminatePlayer(gamePlayer);
            } else {
                plugin.getGameManager().respawnPlayer(gamePlayer);
            }
        });
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(event.getPlayer());
        if (gamePlayer == null) {
            return;
        }
        var spawn = gamePlayer.getArena().getOrCreateTeam(gamePlayer.getTeam()).getSpawnPoint();
        if (spawn != null) {
            event.setRespawnLocation(spawn);
        }
    }
}
