package com.example.bedwars.shop;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.game.GamePlayer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class ShopManager {

    private final BedWarsPlugin plugin;

    public ShopManager(BedWarsPlugin plugin) {
        this.plugin = plugin;
    }

    public void purchase(Player player, GamePlayer gamePlayer, ShopItem item) {
        if (!hasAmount(player.getInventory(), item.getCostMaterial(), item.getCostAmount())) {
            player.sendMessage(ChatColor.RED + "You don't have enough " + formatMaterial(item.getCostMaterial()) + ".");
            return;
        }
        removeAmount(player.getInventory(), item.getCostMaterial(), item.getCostAmount());
        item.getAction().apply(plugin, gamePlayer, player);
        player.sendMessage(ChatColor.GREEN + "Purchased " + displayName(item) + ChatColor.GREEN + "!");
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
    }

    public boolean canAffordUpgrade(Player player, Material material, int amount) {
        if (!hasAmount(player.getInventory(), material, amount)) {
            player.sendMessage(ChatColor.RED + "You don't have enough " + formatMaterial(material) + ".");
            return false;
        }
        removeAmount(player.getInventory(), material, amount);
        return true;
    }

    private boolean hasAmount(PlayerInventory inventory, Material material, int amount) {
        int found = 0;
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() == material) {
                found += item.getAmount();
                if (found >= amount) {
                    return true;
                }
            }
        }
        return false;
    }

    private void removeAmount(PlayerInventory inventory, Material material, int amount) {
        int remaining = amount;
        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() != material) {
                continue;
            }
            int take = Math.min(remaining, item.getAmount());
            item.setAmount(item.getAmount() - take);
            remaining -= take;
            if (item.getAmount() <= 0) {
                inventory.setItem(i, null);
            }
        }
    }

    private String formatMaterial(Material material) {
        String name = material.name().replace('_', ' ').toLowerCase(java.util.Locale.ROOT);
        return name;
    }

    private String displayName(ShopItem item) {
        if (item.getIcon().hasItemMeta() && item.getIcon().getItemMeta().hasDisplayName()) {
            return item.getIcon().getItemMeta().getDisplayName();
        }
        return item.getIcon().getType().name();
    }
}
