package com.example.bukkitdemo.commands;

import com.example.bukkitdemo.WarpManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarpCommand implements CommandExecutor {

    private final WarpManager warpManager;

    public WarpCommand(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <name>");
            return true;
        }

        String name = args[0];

        if (label.equalsIgnoreCase("setwarp")) {
            if (!player.hasPermission("bukkitdemo.warp.set")) {
                player.sendMessage(ChatColor.RED + "You don't have permission to do that.");
                return true;
            }
            warpManager.setWarp(name, player.getLocation());
            player.sendMessage(ChatColor.GREEN + "Warp '" + name + "' set.");
            return true;
        }

        // /warp <name>
        Location location = warpManager.getWarp(name).orElse(null);
        if (location == null) {
            player.sendMessage(ChatColor.RED + "No warp named '" + name + "' exists.");
            return true;
        }
        player.teleport(location);
        player.sendMessage(ChatColor.GREEN + "Warped to '" + name + "'.");
        return true;
    }
}
