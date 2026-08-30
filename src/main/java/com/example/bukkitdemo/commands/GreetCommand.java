package com.example.bukkitdemo.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GreetCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = args.length > 0 ? args[0] : (sender instanceof Player ? sender.getName() : "there");
        sender.sendMessage(ChatColor.AQUA + "Hello, " + name + "!");
        return true;
    }
}
