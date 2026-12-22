package com.example.bedwars;

import com.example.bedwars.arena.ArenaManager;
import com.example.bedwars.commands.BedWarsCommand;
import com.example.bedwars.game.GameManager;
import com.example.bedwars.game.KitGiver;
import com.example.bedwars.listeners.BlockChangeListener;
import com.example.bedwars.listeners.DamageListener;
import com.example.bedwars.listeners.GuiListener;
import com.example.bedwars.listeners.PlayerConnectionListener;
import com.example.bedwars.listeners.PlayerDeathListener;
import com.example.bedwars.listeners.ShopInteractListener;
import com.example.bedwars.shop.ShopManager;
import com.example.bedwars.util.ChatInputManager;
import com.example.bedwars.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

public final class BedWarsPlugin extends JavaPlugin {

    private ArenaManager arenaManager;
    private GameManager gameManager;
    private ShopManager shopManager;
    private KitGiver kitGiver;
    private ChatInputManager chatInput;
    private Location hubLocation;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        arenaManager = new ArenaManager(this);
        gameManager = new GameManager(this);
        shopManager = new ShopManager(this);
        kitGiver = new KitGiver(this);
        chatInput = new ChatInputManager();
        hubLocation = LocationUtil.read(getConfig(), "hub");

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockChangeListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new DamageListener(this), this);

        BedWarsCommand command = new BedWarsCommand(this);
        getCommand("bedwars").setExecutor(command);
        getCommand("bedwars").setTabCompleter(command);

        getLogger().info("BedWars enabled with " + arenaManager.getArenas().size() + " arena(s) loaded.");
    }

    @Override
    public void onDisable() {
        getLogger().info("BedWars disabled.");
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public ShopManager getShopManager() {
        return shopManager;
    }

    public KitGiver getKitGiver() {
        return kitGiver;
    }

    public ChatInputManager getChatInput() {
        return chatInput;
    }

    public Location getHubLocation() {
        return hubLocation;
    }

    public void setHubLocation(Location location) {
        this.hubLocation = location;
        LocationUtil.write(getConfig(), "hub", location);
        saveConfig();
    }
}
