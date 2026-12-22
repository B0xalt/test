package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ShopPointListGui extends Gui {

    private final BedWarsPlugin plugin;
    private final Arena arena;

    public ShopPointListGui(BedWarsPlugin plugin, Arena arena) {
        super("Shop Points: " + arena.getName(), 54);
        this.plugin = plugin;
        this.arena = arena;
        render();
    }

    private void render() {
        clear();
        int slot = 0;
        for (Location loc : new java.util.ArrayList<>(arena.getShopPoints())) {
            if (slot >= 20) {
                break;
            }
            setButton(slot++, locationIcon(Material.EMERALD, "&aItem Shop", loc), event -> {
                arena.getShopPoints().remove(loc);
                plugin.getArenaManager().save();
                render();
            });
        }
        for (Location loc : new java.util.ArrayList<>(arena.getUpgradeShopPoints())) {
            if (slot >= 40) {
                break;
            }
            setButton(slot++, locationIcon(Material.DIAMOND, "&bUpgrade Shop", loc), event -> {
                arena.getUpgradeShopPoints().remove(loc);
                plugin.getArenaManager().save();
                render();
            });
        }

        setButton(45, new ItemBuilder(Material.EMERALD).name("&aAdd Item Shop Here").build(), event -> {
            Player player = (Player) event.getWhoClicked();
            arena.getShopPoints().add(player.getLocation());
            plugin.getArenaManager().save();
            player.sendMessage(ChatColor.GREEN + "Added an item shop point. A villager will spawn there in-game.");
            render();
        });

        setButton(46, new ItemBuilder(Material.DIAMOND).name("&bAdd Upgrade Shop Here").build(), event -> {
            Player player = (Player) event.getWhoClicked();
            arena.getUpgradeShopPoints().add(player.getLocation());
            plugin.getArenaManager().save();
            player.sendMessage(ChatColor.GREEN + "Added an upgrade shop point. A villager will spawn there in-game.");
            render();
        });

        setButton(49, new ItemBuilder(Material.ARROW).name("&7Back").build(),
                event -> new ArenaSetupGui(plugin, arena).open((Player) event.getWhoClicked()));
    }

    private org.bukkit.inventory.ItemStack locationIcon(Material material, String name, Location loc) {
        return new ItemBuilder(material)
                .name(name)
                .lore("&7At: &f" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ(),
                        "", "&cClick to remove")
                .build();
    }
}
