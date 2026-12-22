package com.example.bedwars.listeners;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.game.GamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamageListener implements Listener {

    private final BedWarsPlugin plugin;

    public DamageListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player);
        if (gamePlayer == null) {
            return;
        }
        double multiplier = gamePlayer.getArena().getOrCreateTeam(gamePlayer.getTeam())
                .getUpgrades().damageReductionMultiplier();
        if (multiplier < 1.0) {
            event.setDamage(event.getDamage() * multiplier);
        }
    }
}
