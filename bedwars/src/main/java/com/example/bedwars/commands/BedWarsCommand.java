package com.example.bedwars.commands;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.ArenaState;
import com.example.bedwars.gui.ArenaSetupGui;
import com.example.bedwars.gui.MainMenuGui;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BedWarsCommand implements CommandExecutor, TabCompleter {

    private final BedWarsPlugin plugin;

    public BedWarsCommand(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player && player.hasPermission("bedwars.admin")) {
                new MainMenuGui(plugin).open(player);
                return true;
            }
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "create" -> create(sender, args);
            case "delete" -> delete(sender, args);
            case "setup" -> setup(sender, args);
            case "list" -> list(sender);
            case "join" -> join(sender, args);
            case "leave" -> leave(sender);
            case "sethub" -> setHub(sender);
            default -> sendHelp(sender);
        }
        return true;
    }

    private void create(CommandSender sender, String[] args) {
        if (!requireAdmin(sender) || args.length < 2) {
            if (args.length < 2) {
                sender.sendMessage(ChatColor.RED + "Usage: /bw create <name>");
            }
            return;
        }
        if (plugin.getArenaManager().get(args[1]) != null) {
            sender.sendMessage(ChatColor.RED + "An arena with that name already exists.");
            return;
        }
        plugin.getArenaManager().create(args[1]);
        sender.sendMessage(ChatColor.GREEN + "Created arena '" + args[1] + "'. Use /bw setup " + args[1] + " to configure it.");
    }

    private void delete(CommandSender sender, String[] args) {
        if (!requireAdmin(sender) || args.length < 2) {
            if (args.length < 2) {
                sender.sendMessage(ChatColor.RED + "Usage: /bw delete <name>");
            }
            return;
        }
        if (plugin.getArenaManager().get(args[1]) == null) {
            sender.sendMessage(ChatColor.RED + "No such arena.");
            return;
        }
        plugin.getArenaManager().delete(args[1]);
        sender.sendMessage(ChatColor.GREEN + "Deleted arena '" + args[1] + "'.");
    }

    private void setup(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Players only.");
            return;
        }
        if (!requireAdmin(sender)) {
            return;
        }
        if (args.length < 2) {
            new MainMenuGui(plugin).open(player);
            return;
        }
        Arena arena = plugin.getArenaManager().get(args[1]);
        if (arena == null) {
            player.sendMessage(ChatColor.RED + "No such arena.");
            return;
        }
        new ArenaSetupGui(plugin, arena).open(player);
    }

    private void list(CommandSender sender) {
        if (plugin.getArenaManager().getArenas().isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "No arenas have been created yet.");
            return;
        }
        sender.sendMessage(ChatColor.GOLD + "Arenas:");
        for (Arena arena : plugin.getArenaManager().getArenas().values()) {
            boolean open = arena.getState() == ArenaState.WAITING || arena.getState() == ArenaState.STARTING;
            sender.sendMessage((open ? ChatColor.GREEN : ChatColor.GRAY) + "- " + arena.getName()
                    + ChatColor.GRAY + " (" + arena.getState() + ", "
                    + plugin.getGameManager().countWaiting(arena) + "/" + arena.getMaxPlayers() + ")");
        }
    }

    private void join(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Players only.");
            return;
        }
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage: /bw join <arena>");
            return;
        }
        Arena arena = plugin.getArenaManager().get(args[1]);
        if (arena == null) {
            player.sendMessage(ChatColor.RED + "No such arena.");
            return;
        }
        plugin.getGameManager().join(player, arena);
    }

    private void leave(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Players only.");
            return;
        }
        plugin.getGameManager().leave(player);
    }

    private void setHub(CommandSender sender) {
        if (!(sender instanceof Player player) || !requireAdmin(sender)) {
            return;
        }
        plugin.setHubLocation(player.getLocation());
        sender.sendMessage(ChatColor.GREEN + "Hub location set.");
    }

    private boolean requireAdmin(CommandSender sender) {
        if (!sender.hasPermission("bedwars.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return false;
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "BedWars");
        sender.sendMessage(ChatColor.YELLOW + "/bw join <arena>" + ChatColor.GRAY + " - join a game");
        sender.sendMessage(ChatColor.YELLOW + "/bw leave" + ChatColor.GRAY + " - leave your current game");
        sender.sendMessage(ChatColor.YELLOW + "/bw list" + ChatColor.GRAY + " - list arenas");
        if (sender.hasPermission("bedwars.admin")) {
            sender.sendMessage(ChatColor.YELLOW + "/bw create <name>" + ChatColor.GRAY + " - create an arena");
            sender.sendMessage(ChatColor.YELLOW + "/bw setup <name>" + ChatColor.GRAY + " - open the setup GUI");
            sender.sendMessage(ChatColor.YELLOW + "/bw delete <name>" + ChatColor.GRAY + " - delete an arena");
            sender.sendMessage(ChatColor.YELLOW + "/bw sethub" + ChatColor.GRAY + " - set the hub return point");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = new ArrayList<>(List.of("join", "leave", "list"));
            if (sender.hasPermission("bedwars.admin")) {
                options.addAll(List.of("create", "delete", "setup", "sethub"));
            }
            return filter(options, args[0]);
        }
        if (args.length == 2 && List.of("join", "setup", "delete").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(new ArrayList<>(plugin.getArenaManager().getArenas().values().stream()
                    .map(Arena::getName).toList()), args[1]);
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String prefix) {
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))) {
                result.add(option);
            }
        }
        return result;
    }
}
