package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.GeneratorPoint;
import com.example.bedwars.arena.GeneratorType;
import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class GeneratorTeamPickerGui extends Gui {

    public GeneratorTeamPickerGui(BedWarsPlugin plugin, Arena arena, GeneratorType type) {
        super("Owning Team?", 27);

        int slot = 0;
        for (TeamColor color : arena.getTeams().keySet()) {
            setButton(slot++, new ItemBuilder(color.getWoolMaterial()).name(color.coloredName()).build(),
                    event -> addAndReturn(plugin, arena, type, color, (Player) event.getWhoClicked()));
        }

        setButton(22, new ItemBuilder(Material.BARRIER).name("&fNeutral (no team)").build(),
                event -> addAndReturn(plugin, arena, type, null, (Player) event.getWhoClicked()));
    }

    private void addAndReturn(BedWarsPlugin plugin, Arena arena, GeneratorType type, TeamColor color, Player player) {
        arena.getGenerators().add(new GeneratorPoint(type, player.getLocation(), color));
        plugin.getArenaManager().save();
        player.sendMessage(ChatColor.GREEN + "Added a " + type.name() + " generator"
                + (color != null ? " for " + color.coloredName() + ChatColor.GREEN : "") + ".");
        new GeneratorListGui(plugin, arena).open(player);
    }
}
