package com.example.bedwars.listeners;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.game.GamePlayer;
import com.example.bedwars.gui.PlayerShopGui;
import com.example.bedwars.gui.TeamUpgradeGui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class ShopInteractListener implements Listener {

    private final BedWarsPlugin plugin;

    public ShopInteractListener(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        String shopType = plugin.getGameManager().getShopType(event.getRightClicked());
        if (shopType == null) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player);
        if (gamePlayer == null) {
            return;
        }
        if (shopType.equals("upgrade")) {
            new TeamUpgradeGui(plugin, gamePlayer).open(player);
        } else {
            new PlayerShopGui(plugin, gamePlayer).open(player);
        }
    }
}
