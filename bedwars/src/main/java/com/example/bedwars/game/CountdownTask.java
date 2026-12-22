package com.example.bedwars.game;

import com.example.bedwars.arena.Arena;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

class CountdownTask extends BukkitRunnable {

    private final GameManager gameManager;
    private final Arena arena;
    private int secondsLeft;

    CountdownTask(GameManager gameManager, Arena arena, int seconds) {
        this.gameManager = gameManager;
        this.arena = arena;
        this.secondsLeft = seconds;
    }

    @Override
    public void run() {
        if (gameManager.countWaiting(arena) < arena.getMinPlayers()) {
            broadcast(ChatColor.RED + "Not enough players, countdown cancelled.");
            gameManager.resetCountdown(arena);
            cancel();
            return;
        }

        if (secondsLeft <= 0) {
            cancel();
            gameManager.startGame(arena);
            return;
        }

        if (secondsLeft <= 5 || secondsLeft % 10 == 0) {
            broadcast(ChatColor.YELLOW + "Starting in " + ChatColor.BOLD + secondsLeft
                    + ChatColor.YELLOW + (secondsLeft == 1 ? " second..." : " seconds..."));
        }
        secondsLeft--;
    }

    private void broadcast(String message) {
        for (var uuid : gameManager.getWaitingPlayers(arena)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }
}
