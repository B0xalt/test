package com.example.bedwars.listeners;

import com.example.bedwars.BedWarsPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final BedWarsPlugin plugin;

    public PlayerConnectionListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getGameManager().handleQuit(event.getPlayer());
    }
}
