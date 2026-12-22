package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class MainMenuGui extends Gui {

    private final BedWarsPlugin plugin;

    public MainMenuGui(BedWarsPlugin plugin) {
        super("BedWars Arenas", 27);
        this.plugin = plugin;
        render();
    }

    private void render() {
        clear();
        int slot = 0;
        for (Arena arena : plugin.getArenaManager().getArenas().values()) {
            if (slot >= 18) {
                break;
            }
            setButton(slot++, new ItemBuilder(Material.ITEM_FRAME)
                    .name("&e" + arena.getName())
                    .lore("&7State: &f" + arena.getState(),
                            "&7Teams: &f" + arena.getTeams().size(),
                            "&7Min players: &f" + arena.getMinPlayers(),
                            "",
                            "&aClick to edit")
                    .build(),
                    event -> new ArenaSetupGui(plugin, arena).open((Player) event.getWhoClicked()));
        }

        setButton(26, new ItemBuilder(Material.EMERALD_BLOCK)
                .name("&aCreate New Arena")
                .build(),
                event -> {
                    Player player = (Player) event.getWhoClicked();
                    plugin.getChatInput().prompt(player, "Type the new arena's name in chat:", name -> {
                        if (plugin.getArenaManager().get(name) != null) {
                            player.sendMessage(org.bukkit.ChatColor.RED + "An arena with that name already exists.");
                            return;
                        }
                        Arena arena = plugin.getArenaManager().create(name);
                        player.sendMessage(org.bukkit.ChatColor.GREEN + "Created arena '" + name + "'. Opening setup...");
                        plugin.getServer().getScheduler().runTask(plugin, () -> new ArenaSetupGui(plugin, arena).open(player));
                    });
                });
    }
}
