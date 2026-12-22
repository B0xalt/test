package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.game.GamePlayer;
import com.example.bedwars.shop.TeamUpgrades;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class TeamUpgradeGui extends Gui {

    private final BedWarsPlugin plugin;
    private final GamePlayer gamePlayer;
    private final TeamData team;

    public TeamUpgradeGui(BedWarsPlugin plugin, GamePlayer gamePlayer) {
        super("Team Upgrades", 27);
        this.plugin = plugin;
        this.gamePlayer = gamePlayer;
        this.team = gamePlayer.getArena().getOrCreateTeam(gamePlayer.getTeam());
        render();
    }

    private void render() {
        clear();
        TeamUpgrades upgrades = team.getUpgrades();

        setButton(10, forgeIcon(upgrades), event -> {
            Player player = (Player) event.getWhoClicked();
            if (upgrades.getForgeTier() >= TeamUpgrades.MAX_FORGE_TIER) {
                player.sendMessage(ChatColor.RED + "Forge is already maxed.");
                return;
            }
            Material costMaterial = upgrades.getForgeTier() == 0 ? Material.IRON_INGOT : Material.GOLD_INGOT;
            int cost = TeamUpgrades.forgeCost(upgrades.getForgeTier());
            if (plugin.getShopManager().canAffordUpgrade(player, costMaterial, cost)) {
                upgrades.upgradeForge();
                player.sendMessage(ChatColor.GREEN + "Forge upgraded!");
                render();
            }
        });

        setButton(11, sharpenedIcon(upgrades), event -> {
            Player player = (Player) event.getWhoClicked();
            if (upgrades.getSharpenedLevel() >= TeamUpgrades.MAX_SHARPENED_LEVEL) {
                player.sendMessage(ChatColor.RED + "Sharpened Swords is already maxed.");
                return;
            }
            int cost = TeamUpgrades.sharpenedCost(upgrades.getSharpenedLevel());
            if (plugin.getShopManager().canAffordUpgrade(player, Material.DIAMOND, cost)) {
                upgrades.upgradeSharpened();
                player.sendMessage(ChatColor.GREEN + "Sharpened Swords upgraded! Takes effect on next respawn.");
                render();
            }
        });

        setButton(12, reinforcedIcon(upgrades), event -> {
            Player player = (Player) event.getWhoClicked();
            if (upgrades.getReinforcedLevel() >= TeamUpgrades.MAX_REINFORCED_LEVEL) {
                player.sendMessage(ChatColor.RED + "Reinforced Armor is already maxed.");
                return;
            }
            int cost = TeamUpgrades.reinforcedCost(upgrades.getReinforcedLevel());
            if (plugin.getShopManager().canAffordUpgrade(player, Material.DIAMOND, cost)) {
                upgrades.upgradeReinforced();
                player.sendMessage(ChatColor.GREEN + "Reinforced Armor upgraded! Takes effect on next respawn.");
                render();
            }
        });

        setButton(13, new ItemBuilder(Material.POTION)
                .name(upgrades.isHealPool() ? "&aHeal Pool (owned)" : "&fHeal Pool")
                .lore(upgrades.isHealPool()
                        ? new String[]{"&7Heals players standing near your bed"}
                        : new String[]{"&7Heals players standing near your bed", "", "&7Cost: &f" + TeamUpgrades.HEAL_POOL_COST_DIAMONDS + " diamonds"})
                .build(),
                event -> {
                    if (upgrades.isHealPool()) {
                        return;
                    }
                    Player player = (Player) event.getWhoClicked();
                    if (plugin.getShopManager().canAffordUpgrade(player, Material.DIAMOND, TeamUpgrades.HEAL_POOL_COST_DIAMONDS)) {
                        upgrades.setHealPool(true);
                        player.sendMessage(ChatColor.GREEN + "Heal Pool purchased for your team!");
                        render();
                    }
                });

        for (int i = 0; i < TeamUpgrades.MAX_QUEUED_TRAPS; i++) {
            int index = i;
            boolean filled = upgrades.getTrapQueue().size() > index;
            com.example.bedwars.shop.TrapType[] queued = upgrades.getTrapQueue().toArray(new com.example.bedwars.shop.TrapType[0]);
            setButton(19 + i, filled
                    ? new ItemBuilder(Material.TRIPWIRE_HOOK).name("&e" + queued[index].getDisplayName())
                        .lore("&7" + queued[index].getDescription(), "", "&7Slot " + (index + 1)).build()
                    : new ItemBuilder(Material.GRAY_DYE).name("&7Empty Trap Slot " + (index + 1))
                        .lore("&7Cost: &f" + TeamUpgrades.TRAP_COST_DIAMONDS + " diamond", "", "&aClick to buy a trap").build(),
                    event -> {
                        if (filled) {
                            return;
                        }
                        new TrapPickerGui(plugin, gamePlayer).open((Player) event.getWhoClicked());
                    });
        }

        setButton(26, new ItemBuilder(Material.ARROW).name("&7Back").build(),
                event -> new PlayerShopGui(plugin, gamePlayer).open((Player) event.getWhoClicked()));
    }

    private org.bukkit.inventory.ItemStack forgeIcon(TeamUpgrades upgrades) {
        String nextCostDesc = upgrades.getForgeTier() >= TeamUpgrades.MAX_FORGE_TIER ? "&aMAXED"
                : "&7Cost: &f" + TeamUpgrades.forgeCost(upgrades.getForgeTier()) + " "
                + (upgrades.getForgeTier() == 0 ? "iron" : "gold");
        return new ItemBuilder(Material.FURNACE)
                .name("&eForge &7(Tier " + upgrades.getForgeTier() + "/" + TeamUpgrades.MAX_FORGE_TIER + ")")
                .lore("&7Speeds up your team's generators", "", nextCostDesc)
                .build();
    }

    private org.bukkit.inventory.ItemStack sharpenedIcon(TeamUpgrades upgrades) {
        String costDesc = upgrades.getSharpenedLevel() >= TeamUpgrades.MAX_SHARPENED_LEVEL ? "&aMAXED"
                : "&7Cost: &f" + TeamUpgrades.sharpenedCost(upgrades.getSharpenedLevel()) + " diamonds";
        return new ItemBuilder(Material.IRON_SWORD)
                .name("&eSharpened Swords &7(Level " + upgrades.getSharpenedLevel() + "/" + TeamUpgrades.MAX_SHARPENED_LEVEL + ")")
                .lore("&7+1 Sharpness per level on respawn", "", costDesc)
                .build();
    }

    private org.bukkit.inventory.ItemStack reinforcedIcon(TeamUpgrades upgrades) {
        String costDesc = upgrades.getReinforcedLevel() >= TeamUpgrades.MAX_REINFORCED_LEVEL ? "&aMAXED"
                : "&7Cost: &f" + TeamUpgrades.reinforcedCost(upgrades.getReinforcedLevel()) + " diamonds";
        return new ItemBuilder(Material.SHIELD)
                .name("&eReinforced Armor &7(Level " + upgrades.getReinforcedLevel() + "/" + TeamUpgrades.MAX_REINFORCED_LEVEL + ")")
                .lore("&7Reduces damage taken by your team", "", costDesc)
                .build();
    }
}
