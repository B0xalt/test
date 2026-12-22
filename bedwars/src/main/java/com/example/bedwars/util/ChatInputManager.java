package com.example.bedwars.util;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * One-shot chat prompts for the few setup steps that need a typed name
 * (e.g. naming a new arena) rather than a GUI click.
 */
public class ChatInputManager {

    private final Map<UUID, Consumer<String>> awaiting = new ConcurrentHashMap<>();

    public void prompt(Player player, String message, Consumer<String> callback) {
        player.closeInventory();
        awaiting.put(player.getUniqueId(), callback);
        player.sendMessage(ChatColor.YELLOW + message + ChatColor.GRAY + " (type 'cancel' to abort)");
    }

    /** Returns true if this message was consumed as a pending prompt. */
    public boolean handle(Player player, String message) {
        Consumer<String> callback = awaiting.remove(player.getUniqueId());
        if (callback == null) {
            return false;
        }
        if (message.equalsIgnoreCase("cancel")) {
            player.sendMessage(ChatColor.RED + "Cancelled.");
            return true;
        }
        callback.accept(message);
        return true;
    }

    public boolean isAwaiting(Player player) {
        return awaiting.containsKey(player.getUniqueId());
    }
}
