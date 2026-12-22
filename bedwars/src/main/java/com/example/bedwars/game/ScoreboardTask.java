package com.example.bedwars.game;

import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.arena.TeamData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

class ScoreboardTask extends BukkitRunnable {

    private final GameManager gameManager;
    private final Arena arena;

    ScoreboardTask(GameManager gameManager, Arena arena) {
        this.gameManager = gameManager;
        this.arena = arena;
    }

    @Override
    public void run() {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = board.registerNewObjective("bedwars", "dummy",
                ChatColor.YELLOW + "" + ChatColor.BOLD + arena.getName());
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        int line = arena.getTeams().size() + 1;
        objective.getScore(ChatColor.GRAY + "----------------").setScore(line--);
        for (TeamColor color : arena.getTeams().keySet()) {
            TeamData team = arena.getTeams().get(color);
            String status = team.isBedDestroyed() ? ChatColor.RED + "" + aliveCount(team) : ChatColor.GREEN + "BED";
            String entry = color.getChatColor() + "" + color.name().charAt(0) + ChatColor.GRAY + " "
                    + color.displayName() + ChatColor.WHITE + ": " + status;
            objective.getScore(entry).setScore(line--);
        }
        objective.getScore(ChatColor.DARK_GRAY + "play.example.com").setScore(line);

        for (var uuid : gameManager.getGamePlayers(arena)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.setScoreboard(board);
            }
        }
    }

    private int aliveCount(TeamData team) {
        int alive = 0;
        for (var member : team.getMembers()) {
            GamePlayer gamePlayer = gameManager.getGamePlayer(member);
            if (gamePlayer != null && gamePlayer.isAlive()) {
                alive++;
            }
        }
        return alive;
    }
}
