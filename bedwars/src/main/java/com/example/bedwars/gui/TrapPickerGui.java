package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.game.GamePlayer;
import com.example.bedwars.shop.TeamUpgrades;
import com.example.bedwars.shop.TrapType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class TrapPickerGui extends Gui {

    public TrapPickerGui(BedWarsPlugin plugin, GamePlayer gamePlayer) {
        super("Choose a Trap", 9);
        TeamData team = gamePlayer.getArena().getOrCreateTeam(gamePlayer.getTeam());

        int slot = 0;
        for (TrapType trap : TrapType.values()) {
            ItemStack icon = new com.example.bedwars.util.ItemBuilder(Material.TRIPWIRE_HOOK)
                    .name("&e" + trap.getDisplayName())
                    .lore("&7" + trap.getDescription(), "", "&7Cost: &f" + TeamUpgrades.TRAP_COST_DIAMONDS + " diamond")
                    .build();
            setButton(slot++, icon, event -> {
                Player player = (Player) event.getWhoClicked();
                if (!plugin.getShopManager().canAffordUpgrade(player, Material.DIAMOND, TeamUpgrades.TRAP_COST_DIAMONDS)) {
                    return;
                }
                if (!team.getUpgrades().queueTrap(trap)) {
                    player.sendMessage(ChatColor.RED + "Trap queue is full.");
                    return;
                }
                player.sendMessage(ChatColor.GREEN + "Queued " + trap.getDisplayName() + ChatColor.GREEN + "!");
                new TeamUpgradeGui(plugin, gamePlayer).open(player);
            });
        }
    }
}
