package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.ArenaState;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

public class ArenaSetupGui extends Gui {

    private final BedWarsPlugin plugin;
    private final Arena arena;
    private boolean confirmingDelete = false;

    public ArenaSetupGui(BedWarsPlugin plugin, Arena arena) {
        super("Setup: " + arena.getName(), 45);
        this.plugin = plugin;
        this.arena = arena;
        render();
    }

    private void render() {
        clear();

        setButton(10, new ItemBuilder(Material.BEACON)
                .name("&eSet Lobby Spawn")
                .lore("&7Current: " + (arena.getLobbySpawn() != null ? "&aset" : "&cnot set"),
                        "", "&aClick while standing where", "&aplayers should wait")
                .build(),
                event -> {
                    Player player = (Player) event.getWhoClicked();
                    arena.setLobbySpawn(player.getLocation());
                    plugin.getArenaManager().save();
                    player.sendMessage(ChatColor.GREEN + "Lobby spawn set.");
                    render();
                });

        setButton(11, new ItemBuilder(Material.ENDER_EYE)
                .name("&eSet Spectator Spawn")
                .lore("&7Current: " + (arena.getSpectatorSpawn() != null ? "&aset" : "&cnot set (falls back to lobby)"),
                        "", "&aClick while standing where", "&aspectators should appear")
                .build(),
                event -> {
                    Player player = (Player) event.getWhoClicked();
                    arena.setSpectatorSpawn(player.getLocation());
                    plugin.getArenaManager().save();
                    player.sendMessage(ChatColor.GREEN + "Spectator spawn set.");
                    render();
                });

        setButton(19, new ItemBuilder(Material.PLAYER_HEAD)
                .name("&eMin Players: &f" + arena.getMinPlayers())
                .lore("&aLeft-click: +1", "&cRight-click: -1")
                .build(),
                event -> {
                    arena.setMinPlayers(arena.getMinPlayers() + (event.getClick() == ClickType.RIGHT ? -1 : 1));
                    plugin.getArenaManager().save();
                    render();
                });

        setButton(20, new ItemBuilder(Material.PLAYER_HEAD)
                .name("&eMax Players Per Team: &f" + arena.getMaxPlayersPerTeam())
                .lore("&aLeft-click: +1", "&cRight-click: -1")
                .build(),
                event -> {
                    arena.setMaxPlayersPerTeam(arena.getMaxPlayersPerTeam() + (event.getClick() == ClickType.RIGHT ? -1 : 1));
                    plugin.getArenaManager().save();
                    render();
                });

        setButton(22, new ItemBuilder(Material.WHITE_BED)
                .name("&eManage Teams")
                .lore("&7Teams configured: &f" + arena.getTeams().size())
                .build(),
                event -> new TeamListGui(plugin, arena).open((Player) event.getWhoClicked()));

        setButton(23, new ItemBuilder(Material.IRON_INGOT)
                .name("&eManage Generators")
                .lore("&7Generators placed: &f" + arena.getGenerators().size())
                .build(),
                event -> new GeneratorListGui(plugin, arena).open((Player) event.getWhoClicked()));

        setButton(24, new ItemBuilder(Material.EMERALD)
                .name("&eManage Shop Points")
                .lore("&7Item shops: &f" + arena.getShopPoints().size(),
                        "&7Upgrade shops: &f" + arena.getUpgradeShopPoints().size())
                .build(),
                event -> new ShopPointListGui(plugin, arena).open((Player) event.getWhoClicked()));

        boolean canActivate = arena.isReadyToLeaveSetup();
        boolean active = arena.getState() != ArenaState.SETUP;
        setButton(31, new ItemBuilder(active ? Material.LIME_DYE : Material.GRAY_DYE)
                .name(active ? "&aArena Enabled" : "&cArena Disabled (Setup Mode)")
                .lore(canActivate ? "&aClick to toggle" :
                        "&cNeeds: lobby spawn, 2+ teams,", "&ceach with a spawn and bed")
                .build(),
                event -> {
                    Player player = (Player) event.getWhoClicked();
                    if (!canActivate && !active) {
                        player.sendMessage(ChatColor.RED + "Arena isn't fully configured yet.");
                        return;
                    }
                    arena.setState(active ? ArenaState.SETUP : ArenaState.WAITING);
                    plugin.getArenaManager().save();
                    render();
                });

        setButton(40, new ItemBuilder(confirmingDelete ? Material.TNT : Material.BARRIER)
                .name(confirmingDelete ? "&cClick again to confirm deletion" : "&cDelete Arena")
                .build(),
                event -> {
                    if (!confirmingDelete) {
                        confirmingDelete = true;
                        render();
                        return;
                    }
                    plugin.getArenaManager().delete(arena.getName());
                    Player player = (Player) event.getWhoClicked();
                    player.sendMessage(ChatColor.RED + "Arena '" + arena.getName() + "' deleted.");
                    new MainMenuGui(plugin).open(player);
                });

        setButton(36, new ItemBuilder(Material.ARROW)
                .name("&7Back")
                .build(),
                event -> new MainMenuGui(plugin).open((Player) event.getWhoClicked()));
    }
}
