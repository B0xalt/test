package com.example.bedwars.listeners;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.game.GamePlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockChangeListener implements Listener {

    private final BedWarsPlugin plugin;

    public BlockChangeListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Arena arena = plugin.getGameManager().getArenaOf(player);
        if (arena == null) {
            return;
        }
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player);
        if (gamePlayer == null) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You can't build while waiting for the game to start.");
            return;
        }
        plugin.getGameManager().trackPlacedBlock(arena, event.getBlock().getLocation());
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (event.getBlock().getType().name().endsWith("_BED")) {
            handleBedBreak(event, player);
            return;
        }

        Arena arena = plugin.getGameManager().getArenaOf(player);
        if (arena == null) {
            return;
        }
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player);
        if (gamePlayer == null) {
            event.setCancelled(true);
            return;
        }
        if (!plugin.getGameManager().untrackPlacedBlock(arena, event.getBlock().getLocation())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You can only break blocks your team placed.");
        }
    }

    private void handleBedBreak(BlockBreakEvent event, Player player) {
        TeamData team = plugin.getGameManager().findBedAt(event.getBlock().getLocation());
        if (team == null) {
            return;
        }
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player);
        if (gamePlayer == null) {
            event.setCancelled(true);
            return;
        }
        if (team.getColor() == gamePlayer.getTeam()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You can't break your own bed!");
            return;
        }
        if (team.isBedDestroyed()) {
            event.setCancelled(true);
            return;
        }
        team.setBedDestroyed(true);
        event.setDropItems(false);
        Arena arena = gamePlayer.getArena();
        for (var member : plugin.getGameManager().getGamePlayers(arena)) {
            Player recipient = plugin.getServer().getPlayer(member);
            if (recipient != null) {
                recipient.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + team.getColor().coloredName()
                        + ChatColor.RED + ChatColor.BOLD + "'s bed was destroyed" + ChatColor.RED
                        + " by " + player.getName() + "!");
                recipient.playSound(recipient.getLocation(), org.bukkit.Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
            }
        }
    }
}
