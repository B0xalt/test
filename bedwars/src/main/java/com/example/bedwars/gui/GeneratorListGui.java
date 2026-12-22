package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.GeneratorPoint;
import com.example.bedwars.arena.GeneratorType;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class GeneratorListGui extends Gui {

    private final BedWarsPlugin plugin;
    private final Arena arena;

    public GeneratorListGui(BedWarsPlugin plugin, Arena arena) {
        super("Generators: " + arena.getName(), 54);
        this.plugin = plugin;
        this.arena = arena;
        render();
    }

    private void render() {
        clear();
        int slot = 0;
        for (GeneratorPoint point : new java.util.ArrayList<>(arena.getGenerators())) {
            if (slot >= 45) {
                break;
            }
            Location loc = point.getLocation();
            setButton(slot++, new ItemBuilder(point.getType().getMaterial())
                    .name("&e" + point.getType().name() + " Generator")
                    .lore("&7Team: " + (point.getTeam() != null ? point.getTeam().coloredName() : "&fNeutral"),
                            "&7At: &f" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ(),
                            "", "&cClick to remove")
                    .build(),
                    event -> {
                        arena.getGenerators().remove(point);
                        plugin.getArenaManager().save();
                        render();
                    });
        }

        setButton(45, new ItemBuilder(GeneratorType.IRON.getMaterial()).name("&fAdd Iron Generator Here").build(),
                event -> new GeneratorTeamPickerGui(plugin, arena, GeneratorType.IRON).open((Player) event.getWhoClicked()));
        setButton(46, new ItemBuilder(GeneratorType.GOLD.getMaterial()).name("&6Add Gold Generator Here").build(),
                event -> new GeneratorTeamPickerGui(plugin, arena, GeneratorType.GOLD).open((Player) event.getWhoClicked()));
        setButton(47, new ItemBuilder(GeneratorType.DIAMOND.getMaterial()).name("&bAdd Diamond Generator Here").build(),
                event -> addNeutral(GeneratorType.DIAMOND, (Player) event.getWhoClicked()));
        setButton(48, new ItemBuilder(GeneratorType.EMERALD.getMaterial()).name("&aAdd Emerald Generator Here").build(),
                event -> addNeutral(GeneratorType.EMERALD, (Player) event.getWhoClicked()));

        setButton(49, new ItemBuilder(Material.ARROW).name("&7Back").build(),
                event -> new ArenaSetupGui(plugin, arena).open((Player) event.getWhoClicked()));
    }

    private void addNeutral(GeneratorType type, Player player) {
        arena.getGenerators().add(new GeneratorPoint(type, player.getLocation(), null));
        plugin.getArenaManager().save();
        player.sendMessage(ChatColor.GREEN + "Added a " + type.name() + " generator.");
        render();
        open(player);
    }
}
