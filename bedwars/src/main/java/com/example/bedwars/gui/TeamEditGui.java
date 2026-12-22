package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.TeamData;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class TeamEditGui extends Gui {

    private final BedWarsPlugin plugin;
    private final Arena arena;
    private final TeamData team;
    private boolean confirmingRemove = false;

    public TeamEditGui(BedWarsPlugin plugin, Arena arena, TeamData team) {
        super(team.getColor().displayName() + " Team: " + arena.getName(), 27);
        this.plugin = plugin;
        this.arena = arena;
        this.team = team;
        render();
    }

    private void render() {
        clear();

        setButton(11, new ItemBuilder(Material.COMPASS)
                .name("&eSet Team Spawn")
                .lore("&7Current: " + (team.getSpawnPoint() != null ? "&aset" : "&cnot set"),
                        "", "&aClick while standing on", "&athis team's spawn pad")
                .build(),
                event -> {
                    Player player = (Player) event.getWhoClicked();
                    team.setSpawnPoint(player.getLocation());
                    plugin.getArenaManager().save();
                    player.sendMessage(ChatColor.GREEN + "Spawn set for " + team.getColor().coloredName() + ChatColor.GREEN + ".");
                    render();
                });

        setButton(15, new ItemBuilder(team.getColor().getBedMaterial())
                .name("&eSet Bed Location")
                .lore("&7Current: " + (team.getBedLocation() != null ? "&aset" : "&cnot set"),
                        "", "&aClick while standing at", "&athis team's bed")
                .build(),
                event -> {
                    Player player = (Player) event.getWhoClicked();
                    team.setBedLocation(player.getLocation());
                    plugin.getArenaManager().save();
                    player.sendMessage(ChatColor.GREEN + "Bed location set for " + team.getColor().coloredName() + ChatColor.GREEN + ".");
                    render();
                });

        setButton(22, new ItemBuilder(confirmingRemove ? Material.TNT : Material.BARRIER)
                .name(confirmingRemove ? "&cClick again to confirm removal" : "&cRemove This Team")
                .build(),
                event -> {
                    if (!confirmingRemove) {
                        confirmingRemove = true;
                        render();
                        return;
                    }
                    arena.removeTeam(team.getColor());
                    plugin.getArenaManager().save();
                    new TeamListGui(plugin, arena).open((Player) event.getWhoClicked());
                });

        setButton(26, new ItemBuilder(Material.ARROW).name("&7Back").build(),
                event -> new TeamListGui(plugin, arena).open((Player) event.getWhoClicked()));
    }
}
