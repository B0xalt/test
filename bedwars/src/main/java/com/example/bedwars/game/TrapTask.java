package com.example.bedwars.game;

import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.shop.TrapType;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

class TrapTask extends BukkitRunnable {

    private static final double TRIGGER_RADIUS = 9.0;
    private static final double HEAL_RADIUS = 6.0;

    private final Arena arena;

    TrapTask(Arena arena) {
        this.arena = arena;
    }

    @Override
    public void run() {
        for (TeamData team : arena.getTeams().values()) {
            if (team.isBedDestroyed() || team.getBedLocation() == null) {
                continue;
            }
            checkTrap(team);
            checkHealPool(team);
        }
    }

    private void checkTrap(TeamData team) {
        TrapType next = team.getUpgrades().getTrapQueue().peekFirst();
        if (next == null) {
            return;
        }
        Player intruder = findNearestEnemy(team, team.getBedLocation(), TRIGGER_RADIUS);
        if (intruder == null) {
            return;
        }
        team.getUpgrades().pollTrap();
        intruder.addPotionEffect(next.getEffect());
        broadcastToTeam(team, ChatColor.GOLD + next.getDisplayName() + ChatColor.YELLOW
                + " triggered on " + intruder.getName() + "!");
        intruder.sendMessage(ChatColor.RED + "You triggered " + team.getColor().coloredName()
                + ChatColor.RED + "'s " + next.getDisplayName() + "!");
    }

    private void checkHealPool(TeamData team) {
        if (!team.getUpgrades().isHealPool()) {
            return;
        }
        Location bed = team.getBedLocation();
        for (var member : team.getMembers()) {
            Player player = org.bukkit.Bukkit.getPlayer(member);
            if (player != null && player.getWorld().equals(bed.getWorld())
                    && player.getLocation().distanceSquared(bed) <= HEAL_RADIUS * HEAL_RADIUS) {
                player.addPotionEffect(new org.bukkit.potion.PotionEffect(PotionEffectType.REGENERATION, 40, 0, true, false));
            }
        }
    }

    private Player findNearestEnemy(TeamData team, Location point, double radius) {
        for (var entity : point.getWorld().getNearbyEntities(point, radius, radius, radius)) {
            if (!(entity instanceof Player player)) {
                continue;
            }
            TeamData playerTeam = arena.findTeamOf(player.getUniqueId());
            if (playerTeam != null && playerTeam != team) {
                return player;
            }
        }
        return null;
    }

    private void broadcastToTeam(TeamData team, String message) {
        for (var member : team.getMembers()) {
            Player player = org.bukkit.Bukkit.getPlayer(member);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }
}
