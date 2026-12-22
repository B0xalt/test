package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class TeamListGui extends Gui {

    private final BedWarsPlugin plugin;
    private final Arena arena;

    public TeamListGui(BedWarsPlugin plugin, Arena arena) {
        super("Teams: " + arena.getName(), 27);
        this.plugin = plugin;
        this.arena = arena;
        render();
    }

    private void render() {
        clear();
        int slot = 0;
        for (TeamColor color : TeamColor.values()) {
            TeamData team = arena.getTeams().get(color);
            boolean configured = team != null;
            setButton(slot++, new ItemBuilder(color.getWoolMaterial())
                    .name(color.coloredName())
                    .lore(configured
                            ? new String[]{"&7Spawn: " + (team.getSpawnPoint() != null ? "&aset" : "&cnot set"),
                              "&7Bed: " + (team.getBedLocation() != null ? "&aset" : "&cnot set"),
                              "", "&aClick to edit"}
                            : new String[]{"&7Not added to this arena", "", "&aClick to add"})
                    .build(),
                    event -> {
                        TeamData t = arena.getOrCreateTeam(color);
                        plugin.getArenaManager().save();
                        new TeamEditGui(plugin, arena, t).open((Player) event.getWhoClicked());
                    });
        }

        setButton(22, new ItemBuilder(Material.ARROW).name("&7Back").build(),
                event -> new ArenaSetupGui(plugin, arena).open((Player) event.getWhoClicked()));
    }
}
