package com.example.bukkitdemo.listeners;

import com.example.bukkitdemo.BukkitDemoPlugin;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final BukkitDemoPlugin plugin;

    public PlayerJoinListener(BukkitDemoPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage(ChatColor.GREEN + "Welcome, " + event.getPlayer().getName() + "!");
        plugin.getLogger().info(event.getPlayer().getName() + " joined the server.");
    }
}
